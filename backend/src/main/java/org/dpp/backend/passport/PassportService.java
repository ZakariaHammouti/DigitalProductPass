package org.dpp.backend.passport;

import org.dpp.backend.exceptions.SerialNumberAlreadyExistsException;
import org.dpp.backend.exceptions.UserNotFoundException;
import org.dpp.backend.productmodel.ProductModel;
import org.dpp.backend.productmodel.ProductModelService;
import org.dpp.backend.user.AppUser;
import org.dpp.backend.user.UserRepository;
import org.dpp.backend.user.UserService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class PassportService {

    private final PassportRepository passportRepository;
    private final ProductModelService productModelService;
    private final UserService userService;

    public PassportService(PassportRepository passportRepository,
                           ProductModelService productModelService, UserService userService) {
        this.passportRepository = passportRepository;
        this.productModelService = productModelService;
        this.userService = userService;
    }

    public void createPassport(CreatePassportRequestDto requestDto,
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
        passportRepository.save(passport);
    }
}
