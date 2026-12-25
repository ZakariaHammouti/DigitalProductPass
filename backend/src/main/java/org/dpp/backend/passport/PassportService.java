package org.dpp.backend.passport;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.dpp.backend.exceptions.*;
import org.dpp.backend.productmodel.ProductModel;
import org.dpp.backend.productmodel.ProductModelService;
import org.dpp.backend.template.*;
import org.dpp.backend.user.AppUser;
import org.dpp.backend.user.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.util.*;
import java.util.List;

@Service
public class PassportService {

    private final PassportRepository passportRepository;
    private final ProductModelService productModelService;
    private final UserService userService;
    private final TemplateService templateService;
    private final ValidationService validationService;
    private final String publicBaseUrl;
    private final CsvService csvService;

    public PassportService(PassportRepository passportRepository,
                           ProductModelService productModelService, UserService userService,
                           TemplateService templateService,
                           ValidationService validationService,
                           @Value("${app.public-base-url}") String publicBaseUrl,
                           CsvService csvService) {
        this.passportRepository = passportRepository;
        this.productModelService = productModelService;
        this.userService = userService;
        this.templateService = templateService;
        this.validationService = validationService;
        this.publicBaseUrl = publicBaseUrl;
        this.csvService = csvService;
    }

    public Passport createPassport(CreatePassportRequestDto requestDto,
                                   String username
    ) {
        AppUser manufacturer = userService.getUserByUsername(username);

        ProductModel model = productModelService.
                getOwnProductModel(requestDto.modelId(), manufacturer);

        if (passportRepository.existsByModelIdAndSerialNumber(model.id(), requestDto.serialNumber())) {
            throw new SerialNumberAlreadyExistsException();
        }

        Instant now = Instant.now();

        List<HistoryEvent> historyEvents = List.of(
                new HistoryEvent(
                        HistoryEventType.PRODUCED,
                        now,
                        manufacturer.company()
                )
        );

        Passport passport = Passport.builder()
                .id(UUID.randomUUID().toString())
                .modelId(model.id())
                .manufacturerId(model.manufacturerId())
                .serialNumber(requestDto.serialNumber())
                .status(PassportStatus.ORIGINAL)
                .published(false)
                .data(Map.of())
                .history(historyEvents)
                .createdAt(now)
                .updatedAt(now)
                .build();
        return passportRepository.save(passport);
    }

    List<PassportOverviewDto> getOwnProductPassports(String username) {
        AppUser manufacturer = userService.getUserByUsername(username);

        List<Passport> passports =
                passportRepository.findAllByManufacturerId(manufacturer.id());

        return passports.stream()
                .map(passport -> new PassportOverviewDto(
                        passport.id(),
                        passport.serialNumber(),
                        stateOf(passport, manufacturer),
                        passport.updatedAt()))
                .toList();
    }

    public byte[] getQrCode(String passportId, String username) {
        Passport passport = getOwnProductPassport(passportId, username);
        if (!passport.published()) {
            throw new PassportNotPublishedException();
        }

        String url = publicBaseUrl + "/p/" + passport.id();

        ProductModel model = productModelService.getOwnProductModel(passport.modelId(), username);

        try {
            BitMatrix matrix = new QRCodeWriter().encode(url, BarcodeFormat.QR_CODE, 300, 300);
            BufferedImage image = new BufferedImage(300, 400, BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics = image.createGraphics();
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0, 0, 300, 400);
            graphics.drawImage(MatrixToImageWriter.toBufferedImage(matrix), 0, 60, null);
            graphics.setColor(Color.BLACK);
            graphics.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
            drawTitle(graphics, model.name());
            graphics.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
            drawCentered(graphics, "SN: " + passport.serialNumber(), 382);
            graphics.dispose();
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ImageIO.write(image, "PNG", outputStream);
            return outputStream.toByteArray();
        } catch (WriterException | IOException e) {
            throw new IllegalStateException("QR-Code konnte nicht erzeugt werden", e);
        }
    }

    private void drawTitle(Graphics2D graphics, String title) {
        FontMetrics metrics = graphics.getFontMetrics();
        int end = title.length();
        while (metrics.stringWidth(title.substring(0, end)) > 280 && title.lastIndexOf(' ', end - 1) > 0) {
            end = title.lastIndexOf(' ', end - 1);
        }
        if (end == title.length()) {
            drawCentered(graphics, title, 45);
            return;
        }
        drawCentered(graphics, title.substring(0, end), 25);
        drawCentered(graphics, title.substring(end + 1), 47);
    }

    private void drawCentered(Graphics2D graphics, String text, int y) {
        FontMetrics metrics = graphics.getFontMetrics();
        String line = text;
        while (metrics.stringWidth(line) > 280) {
            line = line.substring(0, line.length() - 2) + "…";
        }
        graphics.drawString(line, (300 - metrics.stringWidth(line)) / 2, y);
    }

    private PassportState stateOf(Passport passport, AppUser manufacturer) {
        if (passport.published()) {
            return PassportState.PUBLISHED;
        }
        if (validatePassport(passport, manufacturer).isEmpty()) {
            return PassportState.DRAFT;
        }
        return PassportState.INCOMPLETE;
    }

    public Passport getOwnProductPassport(String id, String username) {
        AppUser manufacturer = userService.getUserByUsername(username);
        return getOwnProductPassport(id, manufacturer);
    }

    public Passport getOwnProductPassport(String id, AppUser manufacturer) {
        return passportRepository.findByIdAndManufacturerId(id, manufacturer.id())
                .orElseThrow(PassportNotFoundException::new);
    }

    public void updatePassport(String id,
                               UpdatePassportRequestDto requestDto,
                               String username) {
        AppUser manufacturer = userService.getUserByUsername(username);

        Passport existingPassport = getOwnProductPassport(id, manufacturer);
        if (existingPassport.published()) {
            throw new PassportAlreadyPublishedException();
        }

        if (requestDto.data() == null) return;

        Map<String, Object> data = requestDto.data();

        ProductModel model = productModelService.getOwnProductModel(
                existingPassport.modelId(), manufacturer);

        ProductTemplate template = templateService.getTemplate(model.productType());

        Map<String, List<String>> errors =
                validationService.validationTypes(template, FieldLevel.ITEM, data);

        if (!errors.isEmpty()) {
            throw new InvalidFieldValuesException("Eingaben sind ungültig", errors);
        }

        Instant now = Instant.now();

        Passport updatedPassport = existingPassport.toBuilder()
                .data(data)
                .updatedAt(now)
                .build();
        passportRepository.save(updatedPassport);
    }

    public void deletePassport(String passportId, String username) {
        AppUser manufacturer = userService.getUserByUsername(username);

        Passport existingPassport = getOwnProductPassport(passportId, manufacturer);
        if (existingPassport.published()) {
            throw new PassportAlreadyPublishedException();
        }
        passportRepository.delete(existingPassport);
    }

    public Map<String, List<String>> validatePassport(String id, String username) {
        AppUser manufacturer = userService.getUserByUsername(username);
        Passport passportToValidate = getOwnProductPassport(id, manufacturer);
        return validatePassport(passportToValidate, manufacturer);
    }

    public Map<String, List<String>> validatePassport(Passport passport, AppUser manufacturer) {

        ProductModel modelToValidate = productModelService.getOwnProductModel(
                passport.modelId(), manufacturer);
        ProductTemplate template = templateService.getTemplate(modelToValidate.productType());
        Map<String, List<String>> errors = new HashMap<>();

        errors.putAll(validationService.missingRequiredFields(template, FieldLevel.MODEL, modelToValidate.data()));
        errors.putAll(validationService.missingRequiredFields(template, FieldLevel.ITEM, passport.data()));
        errors.putAll(validationService.validationTypes(template, FieldLevel.MODEL, modelToValidate.data()));
        errors.putAll(validationService.validationTypes(template, FieldLevel.ITEM, passport.data()));

        return errors;
    }

    public Passport publishPassport(String id, String username) {
        AppUser manufacturer = userService.getUserByUsername(username);

        Passport existingPassport = getOwnProductPassport(id, manufacturer);

        if (existingPassport.published()) {
            throw new PassportAlreadyPublishedException();
        }

        Map<String, List<String>> errors = validatePassport(existingPassport, manufacturer);
        if (!errors.isEmpty()) {
            throw new InvalidFieldValuesException("Pass ist unvollständig", errors);
        }

        List<HistoryEvent> listHistoryEvent =
                new ArrayList<>(existingPassport.history());
        Instant now = Instant.now();

        listHistoryEvent.add(new HistoryEvent(HistoryEventType.PUBLISHED,
                now, manufacturer.company()));

        Passport publishPassPort = existingPassport.toBuilder()
                .published(true)
                .updatedAt(now)
                .history(listHistoryEvent)
                .build();

        passportRepository.save(publishPassPort);

        productModelService.lockModel(existingPassport.modelId(), manufacturer);

        return publishPassPort;
    }

    public Passport reportWaste(String passportId, String username) {
        Passport existingPassport = passportRepository.findById(passportId)
                .orElseThrow(PassportNotFoundException::new);

        if (!existingPassport.published()) {
            throw new PassportNotFoundException();
        }

        if (!existingPassport.status().canChangeTo(PassportStatus.WASTE)) {
            throw new StatusChangeNotAllowedException();
        }

        if (passportRepository.findByPredecessorId(passportId).isPresent()) {
            throw new StatusChangeNotAllowedException();
        }
        
        AppUser recycler = userService.getUserByUsername(username);

        List<HistoryEvent> listHistoryEvent =
                new ArrayList<>(existingPassport.history());

        Instant now = Instant.now();

        listHistoryEvent.add(new HistoryEvent(HistoryEventType.REPORTED_AS_WASTE,
                now, recycler.company()));

        Passport changedPassport = existingPassport.toBuilder()
                .status(PassportStatus.WASTE)
                .updatedAt(now)
                .history(listHistoryEvent)
                .build();

        passportRepository.save(changedPassport);

        return changedPassport;
    }

    public int importPassports(byte[] data, String modelId, String username) {

        AppUser manufacturer = userService.getUserByUsername(username);
        ProductModel model = productModelService.getOwnProductModel(modelId,
                manufacturer);

        List<Map<String, String>> rows = csvService.readRows(data);
        Map<String, List<String>> errors = new LinkedHashMap<>();
        Set<String> serialNumbers = new HashSet<>();
        List<Passport> passports = new ArrayList<>();

        ProductTemplate template = templateService.getTemplate(model.productType());

        List<TemplateField> itemFields = template.fields().stream()
                .filter(field -> field.level() == FieldLevel.ITEM)
                .toList();

        List<String> unknownColumns = new ArrayList<>();

        for (String header : rows.getFirst().keySet()) {
            if (!header.equals("Seriennummer")
                    && itemFields.stream().noneMatch(field -> isColumnFor(field, header))) {
                unknownColumns.add("Unbekannte Spalte: " + header);
            }
        }

        if (!unknownColumns.isEmpty()) {
            errors.put("Zeile 1", unknownColumns);
        }

        Instant now = Instant.now();
        HistoryEvent historyEvent = new HistoryEvent(
                HistoryEventType.PRODUCED,
                now,
                manufacturer.company()
        );
        List<HistoryEvent> historyEvents = new ArrayList<>();
        historyEvents.add(historyEvent);

        for (int i = 0; i < rows.size(); i++) {
            String serialNumber = rows.get(i).get("Seriennummer");
            String rowName = "Zeile " + (i + 2);

            if (serialNumber.isEmpty()) {
                errors.put(rowName, List.of("Seriennummer darf nicht leer sein"));
            } else if (serialNumber.length() > 24) {
                errors.put(rowName, List.of("Seriennummer darf höchstens 24 Zeichen lang sein"));
            } else if (!serialNumbers.add(serialNumber)) {
                errors.put(rowName, List.of("Seriennummer kommt in der Datei doppelt vor"));
            } else if (passportRepository.existsByModelIdAndSerialNumber(model.id(), serialNumber)) {
                errors.put(rowName, List.of("Seriennummer existiert bereits"));
            }

            Map<String, Object> passportData = new HashMap<>();

            for (TemplateField field : itemFields) {
                for (Map.Entry<String, String> column : rows.get(i).entrySet()) {
                    if (isColumnFor(field, column.getKey()) && !column.getValue().isEmpty()) {
                        passportData.put(field.name(), column.getValue());
                    }
                }
            }

            Map<String, List<String>> fieldErrors =
                    validationService.validationTypes(template, FieldLevel.ITEM, passportData);

            for (List<String> messages : fieldErrors.values()) {
                errors.putIfAbsent(rowName, messages);
            }

            Passport passport = Passport.builder()
                    .id(UUID.randomUUID().toString())
                    .modelId(model.id())
                    .manufacturerId(model.manufacturerId())
                    .serialNumber(serialNumber)
                    .status(PassportStatus.ORIGINAL)
                    .published(false)
                    .data(passportData)
                    .history(historyEvents)
                    .createdAt(now)
                    .updatedAt(now)
                    .build();

            passports.add(passport);
        }
        if (!errors.isEmpty()) {
            throw new InvalidFieldValuesException("Datei enthält Fehler", errors);
        }

        passportRepository.saveAll(passports);
        return rows.size();
    }

    private boolean isColumnFor(TemplateField field, String header) {
        return header.equals(field.label())
                || header.replace(" ", "").equalsIgnoreCase(field.name());
    }

    public Passport createFollowUpPassport(CreateFollowUpPassportRequestDto dto,
                                           String passportId,
                                           String username) {
        Passport oldPassPort = passportRepository.findById(passportId).
                orElseThrow(PassportNotFoundException::new);

        if (passportRepository.findByPredecessorId(passportId).isPresent()) {
            throw new StatusChangeNotAllowedException();
        }

        if (!oldPassPort.published()) {
            throw new PassportNotFoundException();
        }

        if (!oldPassPort.status().canChangeTo(PassportStatus.REFURBISHED)) {
            throw new StatusChangeNotAllowedException();
        }

        Map<String, Object> data = dto.data();

        if (passportRepository.existsByModelIdAndSerialNumber(oldPassPort.modelId(), dto.serialNumber())) {
            throw new SerialNumberAlreadyExistsException();
        }

        ProductModel model = productModelService.
                getProductModel(oldPassPort.modelId());

        ProductTemplate template = templateService.getTemplate(model.productType());

        Map<String, List<String>> errors = new HashMap<>();
        errors.putAll(validationService.missingRequiredFields(template, FieldLevel.ITEM, data));
        errors.putAll(validationService.validationTypes(template, FieldLevel.ITEM, data));

        if (!errors.isEmpty()) {
            throw new InvalidFieldValuesException("Eingaben sind ungültig", errors);
        }

        AppUser refurbisher = userService.getUserByUsername(username);

        Instant now = Instant.now();

        List<HistoryEvent> historyEvents = List.of(
                new HistoryEvent(
                        HistoryEventType.REFURBISHED,
                        now,
                        refurbisher.company()
                )
        );

        Passport followUpPassport = Passport.builder()
                .id(UUID.randomUUID().toString())
                .modelId(oldPassPort.modelId())
                .manufacturerId(refurbisher.id())
                .serialNumber(dto.serialNumber())
                .status(PassportStatus.REFURBISHED)
                .published(true)
                .data(data)
                .history(historyEvents)
                .createdAt(now)
                .updatedAt(now)
                .predecessorId(passportId)
                .newUsage(dto.newUsage())
                .build();

        return passportRepository.save(followUpPassport);
    }
}
