package com.eshop.catalog.web.controller;

import com.eshop.catalog.domain.model.CatalogItem;
import com.eshop.catalog.web.config.CatalogSettings;
import com.eshop.catalog.web.model.PaginatedItems;
import com.eshop.catalog.web.service.CatalogService;
import com.eshop.catalog.web.service.ImageService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

/** Port of CatalogController: list, details, create, edit and delete catalog items. */
@Controller
@RequestMapping({"/", "/Catalog"})
public class CatalogController {

    private static final Logger log = LoggerFactory.getLogger(CatalogController.class);

    private final CatalogService catalogService;
    private final ImageService imageService;
    private final CatalogSettings settings;

    public CatalogController(CatalogService catalogService, ImageService imageService, CatalogSettings settings) {
        this.catalogService = catalogService;
        this.imageService = imageService;
        this.settings = settings;
    }

    @ModelAttribute("useAzureStorage")
    boolean useAzureStorage() {
        return settings.useAzureStorage();
    }

    @GetMapping({"", "/Index"})
    public String index(@RequestParam(defaultValue = "10") int pageSize,
                        @RequestParam(defaultValue = "0") int pageIndex,
                        Model model) {
        log.info("Now loading... /Catalog/Index?pageSize={}&pageIndex={}", pageSize, pageIndex);
        PaginatedItems<CatalogItem> page = catalogService.getCatalogItemsPaginated(pageSize, pageIndex);
        page.data().forEach(this::addUriPlaceHolder);
        model.addAttribute("model", page);
        model.addAttribute("title", "Index");
        return "catalog/index";
    }

    @GetMapping("/Details/{id}")
    public String details(@PathVariable int id, Model model) {
        model.addAttribute("item", load(id));
        model.addAttribute("title", "Details");
        return "catalog/details";
    }

    @GetMapping("/Create")
    @PreAuthorize("isAuthenticated()")
    public String create(Model model) {
        CatalogItem item = new CatalogItem();
        item.setPictureUri(imageService.urlDefaultImage());
        return form(model, item, "Create");
    }

    @PostMapping("/Create")
    @PreAuthorize("isAuthenticated()")
    public String create(@Valid @ModelAttribute("item") CatalogItem item, BindingResult result, Model model) throws IOException {
        if (result.hasErrors()) {
            item.setPictureUri(imageService.urlDefaultImage());
            return form(model, item, "Create");
        }
        String tempImage = item.getTempImageName();
        catalogService.createCatalogItem(item);
        if (settings.useAzureStorage() && tempImage != null && !tempImage.isBlank()) {
            item.setTempImageName(tempImage);
            imageService.updateImage(item);
            catalogService.updateCatalogItem(item);
        }
        return "redirect:/Catalog";
    }

    @GetMapping("/Edit/{id}")
    @PreAuthorize("isAuthenticated()")
    public String edit(@PathVariable int id, Model model) {
        return form(model, load(id), "Edit");
    }

    @PostMapping("/Edit/{id}")
    @PreAuthorize("isAuthenticated()")
    public String edit(@PathVariable int id, @Valid @ModelAttribute("item") CatalogItem item, BindingResult result, Model model) throws IOException {
        if (item.getId() == null || item.getId() != id) {
            throw new ResponseStatusException(BAD_REQUEST);
        }
        if (result.hasErrors()) {
            addUriPlaceHolder(item);
            return form(model, item, "Edit");
        }
        if (settings.useAzureStorage() && item.getTempImageName() != null && !item.getTempImageName().isBlank()) {
            imageService.updateImage(item);
        }
        catalogService.updateCatalogItem(item);
        return "redirect:/Catalog";
    }

    @GetMapping("/Delete/{id}")
    @PreAuthorize("isAuthenticated()")
    public String delete(@PathVariable int id, Model model) {
        model.addAttribute("item", load(id));
        model.addAttribute("title", "Delete");
        return "catalog/delete";
    }

    @PostMapping("/Delete/{id}")
    @PreAuthorize("isAuthenticated()")
    public String deleteConfirmed(@PathVariable int id) {
        catalogService.removeCatalogItem(load(id));
        return "redirect:/Catalog";
    }

    private CatalogItem load(int id) {
        CatalogItem item = catalogService.findCatalogItem(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
        addUriPlaceHolder(item);
        return item;
    }

    private String form(Model model, CatalogItem item, String title) {
        model.addAttribute("item", item);
        model.addAttribute("brands", catalogService.getCatalogBrands());
        model.addAttribute("types", catalogService.getCatalogTypes());
        model.addAttribute("title", title);
        return "catalog/" + title.toLowerCase();
    }

    private void addUriPlaceHolder(CatalogItem item) {
        item.setPictureUri(imageService.buildUrlImage(item));
    }
}
