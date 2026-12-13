package org.dpp.backend.passportview;

import org.dpp.backend.exceptions.PassportNotFoundException;
import org.dpp.backend.exceptions.ProductModelNotFoundException;
import org.dpp.backend.passport.HistoryEvent;
import org.dpp.backend.passport.Passport;
import org.dpp.backend.passport.PassportRepository;
import org.dpp.backend.productmodel.ProductModel;
import org.dpp.backend.productmodel.ProductModelRepository;
import org.dpp.backend.template.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PassportViewService {
    private final ProductModelRepository productModelRepository;
    private final PassportRepository passportRepository;
    private final TemplateService templateService;

    public PassportViewService(ProductModelRepository productModelRepository,
                               PassportRepository passportRepository,
                               TemplateService templateService) {
        this.productModelRepository = productModelRepository;
        this.passportRepository = passportRepository;
        this.templateService = templateService;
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

        return new PassportViewDto(
                passport.id(),
                passport.serialNumber(),
                productModel.name(),
                passport.status(),
                fields,
                history
        );
    }
}
