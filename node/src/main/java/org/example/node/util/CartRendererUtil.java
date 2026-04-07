package org.example.node.util;

import org.example.commonjpa.entity.Cart;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CartRendererUtil {

    public String renderCart(List<Cart> carts) {
        StringBuilder rendered = new StringBuilder();
        rendered.append("\uD83D\uDED2 Список товаров: \n");
        int num = 1;
        for (Cart cart : carts) {
            rendered.append(num++)
                    .append(". ")
                    .append(cart.getProductName())
                    .append(" - размер: ")
                    .append(cart.getSize())
                    .append("\n");
        }
        return rendered.toString();
    }

    public String renderCartForMessage(List<Cart> carts) {
        StringBuilder rendered = new StringBuilder();
        for (Cart cart : carts) {
            rendered.append(cart.getProductName())
                    .append(" - размер: ")
                    .append(cart.getSize())
                    .append("; ");
        }

        if (!rendered.isEmpty()) {
            rendered.delete(rendered.length() - 2, rendered.length());
            rendered.append(".");
        }

        return rendered.toString();
    }
}
