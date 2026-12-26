package com.operekuta.nbd.config;

import com.operekuta.nbd.product.service.ProductService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(annotations = Controller.class)
public class SiteViewModelAdvice {

    private final ProductService productService;

    public SiteViewModelAdvice(ProductService productService) {
        this.productService = productService;
    }

    @ModelAttribute
    public void addSiteViewModel(Model model, Authentication authentication) {
        model.addAttribute("categories", productService.findCategories());

        boolean authenticated = authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);

        model.addAttribute("authenticated", authenticated);
        model.addAttribute("currentUsername", authenticated ? authentication.getName() : null);
    }
}
