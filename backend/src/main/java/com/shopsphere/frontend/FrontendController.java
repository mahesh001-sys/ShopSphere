
package com.shopsphere.frontend;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class FrontendController {

    @GetMapping({
        "/",
        "/login",
        "/register",
        "/products",
        "/products/{id}",
        "/cart",
        "/checkout",
        "/orders",
        "/404",
        "/admin",
        "/admin/products",
        "/admin/categories",
        "/admin/orders",
        "/admin/payments"
    })
    public String forwardToFrontend() {
        return "forward:/index.html";
    }
}
