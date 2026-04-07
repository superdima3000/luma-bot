package org.example.node.util;

import lombok.RequiredArgsConstructor;
import org.example.commonjpa.entity.Cart;
import org.example.commonjpa.repository.CartRepository;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class TextParserUtil {

    private final CartRendererUtil cartRendererUtil;

    private String messageToAdmin(String itemName){
        StringBuilder message = new StringBuilder();
        message.append(makeGreeting())
                .append(" Меня интересует ")
                .append(itemName)
                .append(", размер _");

        return URLEncoder.encode(message.toString(), StandardCharsets.UTF_8).replace("+", "%20");
    }

    public String linkToAdmin(String itemName){
        StringBuilder message = new StringBuilder();
        message.append("https://t.me/luma_sup?text=")
                .append(messageToAdmin(itemName));

        return message.toString();
    }

    private String makeGreeting(){
        int hour = LocalTime.now().getHour();

        if (hour > 6 && hour <= 12){
            return "Доброе утро!";
        }
        if (hour > 12 && hour <= 18){
            return "Добрый день!";
        }
        if (hour > 18){
            return "Добрый вечер!";
        }
        return "Доброй ночи!";
    }

    public String cartMessage(List<Cart> cart) {
        StringBuilder message = new StringBuilder();
        message.append(makeGreeting());

        if (cart.size() > 1){
            message.append(" Меня интересуют: ");
        } else {
            message.append(" Меня интересует ");
        }

        message.append(cartRendererUtil.renderCartForMessage(cart));

        return URLEncoder.encode(message.toString(), StandardCharsets.UTF_8).replace("+", "%20");
    }
}
