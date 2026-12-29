package ph.com.tteh.service.util.pos;

import org.springframework.stereotype.Component;

@Component
public final class PointOfSaleTerminalHelper {

    public static String getCategoryIcon(String categoryName) {
        String category = categoryName.toLowerCase().trim();

        if (category.contains("cake") || category.contains("dessert")) {
            return "fa-cake-candles";
        }

        if (category.contains("drink") || category.contains("beverage")) {
            return "fa-glass-water";
        }

        if (category.contains("cookie")) {
            return "fa-cookie-bite";
        }

        if (category.contains("signature")) {
            return "fa-martini-glass-citrus";
        }

        if (category.contains("non-coffee") || category.contains("non coffee")) {
            return "fa-glass-water";
        }

        if (category.contains("classic beverage")) {
            return "fa-mug-hot";
        }

        if (category.contains("flavored coffee")) {
            return "fa-mug-saucer";
        }

        if (category.contains("coffee")) {
            return "fa-mug-saucer";
        }

        if (category.contains("muffin")) {
            return "fa-bread-slice";
        }

        if (category.contains("specialties") || category.contains("specialty")) {
            return "fa-star";
        }

        if (category.contains("appetizer") || category.contains("starter")) {
            return "fa-bowl-food";
        }

        if (category.contains("pasta") || category.contains("noodle")) {
            return "fa-utensils";
        }

        if (category.contains("burger")) {
            return "fa-burger";
        }

        if (category.contains("salad")) {
            return "fa-leaf";
        }

        if (category.contains("cheesecake")) {
            return "fa-cheese";
        }

        if (category.contains("bar")) {
            return "fa-grip-lines";
        }

        if (category.contains("tea")) {
            return "fa-mug-hot";
        }

        return "fa-tags";
    }

}
