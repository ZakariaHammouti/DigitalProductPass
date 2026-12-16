package org.dpp.backend.passport;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.dpp.backend.exceptions.*;
import org.dpp.backend.productmodel.ProductModel;
import org.dpp.backend.productmodel.ProductModelService;
import org.dpp.backend.template.FieldLevel;
import org.dpp.backend.template.ProductTemplate;
import org.dpp.backend.template.TemplateService;
import org.dpp.backend.template.ValidationService;
import org.dpp.backend.user.AppUser;
import org.dpp.backend.user.UserService;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.util.*;

@Service
public class PassportService {

    private final PassportRepository passportRepository;
    private final ProductModelService productModelService;
    private final UserService userService;
    private final TemplateService templateService;
    private final ValidationService validationService;
    private final String publicBaseUrl;


    public PassportService(PassportRepository passportRepository,
                           ProductModelService productModelService, UserService userService,
                           TemplateService templateService,
                           ValidationService validationService,
                           @Value("${app.public-base-url}") String publicBaseUrl) {
        this.passportRepository = passportRepository;
        this.productModelService = productModelService;
        this.userService = userService;
        this.templateService = templateService;
        this.validationService = validationService;
        this.publicBaseUrl = publicBaseUrl;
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

        try {
            BitMatrix matrix = new QRCodeWriter().encode(url, BarcodeFormat.QR_CODE, 300, 300);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", outputStream);
            return outputStream.toByteArray();
        } catch (WriterException | IOException e) {
            throw new IllegalStateException("QR-Code konnte nicht erzeugt werden", e);
        }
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
}