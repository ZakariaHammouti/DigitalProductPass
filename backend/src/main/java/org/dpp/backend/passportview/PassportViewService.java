package org.dpp.backend.passportview;

import org.dpp.backend.exceptions.ImageNotFoundException;
import org.dpp.backend.exceptions.PassportNotFoundException;
import org.dpp.backend.exceptions.ProductModelNotFoundException;
import org.dpp.backend.passport.HistoryEvent;
import org.dpp.backend.passport.Passport;
import org.dpp.backend.passport.PassportRepository;
import org.dpp.backend.productmodel.ModelImage;
import org.dpp.backend.productmodel.ModelImageRepository;
import org.dpp.backend.productmodel.ProductModel;
import org.dpp.backend.productmodel.ProductModelRepository;
import org.dpp.backend.template.*;
import org.dpp.backend.user.AppUser;
import org.dpp.backend.user.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PassportViewService {
    private final ProductModelRepository productModelRepository;
    private final PassportRepository passportRepository;
    private final TemplateService templateService;
    private final UserRepository userRepository;
    private final ModelImageRepository modelImageRepository;

    public PassportViewService(ProductModelRepository productModelRepository,
                               PassportRepository passportRepository,
                               TemplateService templateService,
                               UserRepository userRepository,
                               ModelImageRepository modelImageRepository) {
        this.productModelRepository = productModelRepository;
        this.passportRepository = passportRepository;
        this.templateService = templateService;
        this.userRepository = userRepository;
        this.modelImageRepository = modelImageRepository;
    }

    public PassportViewDto getPassportView(String id,
                                           Visibility visibility) {
        Passport passport = passportRepository.findById(id).
                orElseThrow(PassportNotFoundException::new);

        if (!passport.published()) {
            throw new PassportNotFoundException();
        }

        ProductModel productModel = productModelRepository
                .findById(passport.modelId()).
                orElseThrow(ProductModelNotFoundException::new);

        List<ViewField> fields = new ArrayList<>();

        ProductTemplate template = templateService.getTemplate(productModel.productType());

        for (TemplateField field : template.fields()) {

            if (!field.visibility().contains(visibility)) {
                continue;
            }

            if (field.level() == FieldLevel.MODEL) {
                fields.add(new ViewField(field.name(), field.label(),
                        productModel.data().get(field.name())));
            }

            if (field.level() == FieldLevel.ITEM) {
                fields.add(new ViewField(field.name(), field.label(),
                        passport.data().get(field.name())));
            }
        }

        List<HistoryEvent> history = passport.history();

        if (visibility == Visibility.PUBLIC) {
            history = passport.history().stream()
                    .map(event -> new HistoryEvent(event.type(),
                            event.timestamp(),
                            null))
                    .toList();
        }

        String manufacturerCompany = null;
        Optional<AppUser> manufacturer = userRepository.findById(passport.manufacturerId());
        if (manufacturer.isPresent()) {
            manufacturerCompany = manufacturer.get().company();
        }

        return new PassportViewDto(
                passport.id(),
                passport.serialNumber(),
                productModel.name(),
                manufacturerCompany,
                passport.status(),
                fields,
                history,
                passport.predecessorId(),
                passport.newUsage(),
                passportRepository.findByPredecessorId(passport.id())
                        .map(Passport::id)
                        .orElse(null),
                productModel.productType(),
                modelImageRepository.existsById(passport.modelId())
        );
    }

    public ModelImage getImage(String passportId) {
        Passport passport = passportRepository.findById(passportId).
                orElseThrow(PassportNotFoundException::new);

        if (!passport.published()) {
            throw new PassportNotFoundException();
        }

        return modelImageRepository
                .findById(passport.modelId()).
                orElseThrow(ImageNotFoundException::new);
    }
}
