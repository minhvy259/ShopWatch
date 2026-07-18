package controller;

import dal.ProductDAO;
import model.Product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.NumberFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@WebServlet(name = "ChatServlet", urlPatterns = {"/chat"})
public class ChatServlet extends HttpServlet {

    private static final NumberFormat vnFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
    private static final String SHOP_NAME = "ShopWatch";
    private static final String HOTLINE = "1900 6789";
    private static final String FREE_SHIP_THRESHOLD = "5.000.000 VND";

    // Price extraction patterns
    private static final Pattern PRICE_NUMBER_PATTERN = Pattern.compile("(\\d+[.,]?\\d*)\\s*(triệu|tr|m|củ)", Pattern.CASE_INSENSITIVE);
    private static final Pattern PRICE_PLAIN_PATTERN = Pattern.compile("(\\d{6,})", Pattern.CASE_INSENSITIVE);

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        request.setCharacterEncoding("UTF-8");

        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }

        String userMessage = extractJsonValue(sb.toString(), "message").trim();
        if (userMessage.isEmpty()) {
            sendReply(response, "Bạn muốn hỏi gì ạ? 😊", null);
            return;
        }

        String msgLower = userMessage.toLowerCase();

        try {
            ProductDAO dao = new ProductDAO();
            List<Product> allProducts = dao.getAllProducts();

            // ===== 1. GREETING =====
            if (isGreeting(msgLower)) {
                sendReply(response, getGreetingResponse(), null);
                return;
            }

            // ===== 2. SHOP INFO =====
            String shopReply = getShopInfoReply(msgLower);
            if (shopReply != null) {
                sendReply(response, shopReply, null);
                return;
            }

            // ===== 3. BUDGET / PRICE CONSULTATION (highest priority for product queries) =====
            // Detect budget-related messages: "tài chính 20 triệu", "ngân sách 10tr", "dưới 15 triệu", etc.
            if (containsAny(msgLower, "tài chính", "ngân sách", "budget", "tư vấn", "giúp chọn", "nên mua",
                    "gợi ý", "recommend", "suggest", "trở lại", "trở xuống", "dưới",
                    "trong khoảng", "tầm", "khoảng", "từ", "đến")) {
                double[] priceRange = extractPriceRange(msgLower);
                if (priceRange != null) {
                    double minPrice = priceRange[0];
                    double maxPrice = priceRange[1];

                    List<Product> filtered = allProducts.stream()
                            .filter(p -> p.getPrice() >= minPrice && p.getPrice() <= maxPrice)
                            .sorted(Comparator.comparingDouble(Product::getPrice).reversed())
                            .collect(Collectors.toList());

                    if (!filtered.isEmpty()) {
                        // Determine category preferences from message
                        String categoryHint = detectCategory(msgLower);
                        if (categoryHint != null) {
                            int catId = getCategoryId(categoryHint);
                            List<Product> catFiltered = filtered.stream()
                                    .filter(p -> p.getCategoryId() == catId)
                                    .collect(Collectors.toList());
                            if (!catFiltered.isEmpty()) filtered = catFiltered;
                        }

                        // Detect material preference
                        String materialHint = detectMaterial(msgLower);
                        if (materialHint != null) {
                            List<Product> matFiltered = filtered.stream()
                                    .filter(p -> materialHint.equalsIgnoreCase(p.getMaterial()))
                                    .collect(Collectors.toList());
                            if (!matFiltered.isEmpty()) filtered = matFiltered;
                        }

                        // Detect machine type preference
                        String machineHint = detectMachineType(msgLower);
                        if (machineHint != null) {
                            List<Product> mechFiltered = filtered.stream()
                                    .filter(p -> machineHint.equalsIgnoreCase(p.getMachineType()))
                                    .collect(Collectors.toList());
                            if (!mechFiltered.isEmpty()) filtered = mechFiltered;
                        }

                        List<Product> topPicks = filtered.stream().limit(4).collect(Collectors.toList());

                        StringBuilder advice = new StringBuilder();
                        advice.append("💎 Với ngân sách ");
                        if (minPrice > 0 && maxPrice < Double.MAX_VALUE) {
                            advice.append("từ ").append(formatPriceShort(minPrice)).append(" đến ").append(formatPriceShort(maxPrice));
                        } else if (maxPrice < Double.MAX_VALUE) {
                            advice.append("dưới ").append(formatPriceShort(maxPrice));
                        } else {
                            advice.append("trên ").append(formatPriceShort(minPrice));
                        }
                        advice.append(", mình xin tư vấn cho bạn ");
                        advice.append(topPicks.size()).append(" mẫu đồng hồ phù hợp nhất:");

                        // Detailed per-product advice
                        for (int i = 0; i < topPicks.size(); i++) {
                            Product p = topPicks.get(i);
                            advice.append("\\n\\n").append(i + 1).append(". ").append(p.getBrand()).append(" ").append(p.getName());
                            advice.append(" - ").append(vnFormat.format(p.getPrice())).append(" VND");
                            if (p.getOriginalPrice() > p.getPrice()) {
                                advice.append(" (giảm ").append(p.getDiscountPercentage()).append("% từ ");
                                advice.append(vnFormat.format(p.getOriginalPrice())).append(" VND)");
                            }
                            advice.append("\\n   • Loại máy: ").append(p.getMachineType());
                            advice.append(" | Chất liệu dây: ").append(p.getMaterial());
                            if (p.getDescription() != null && !p.getDescription().isEmpty()) {
                                advice.append("\\n   • ").append(p.getDescription());
                            }
                        }

                        advice.append("\\n\\n👉 Bạn muốn xem chi tiết sản phẩm nào? Nhấn vào hình để xem thêm nhé!");

                        sendReply(response, advice.toString(), topPicks);
                    } else {
                        String priceStr = maxPrice < Double.MAX_VALUE ? formatPriceShort(maxPrice) : formatPriceShort(minPrice);
                        sendReply(response, "😔 Rất tiếc, hiện tại shop chưa có sản phẩm nào trong tầm giá " + priceStr
                                + ". Bạn có thể nới rộng ngân sách hoặc xem tất cả sản phẩm bằng cách hỏi \"xem tất cả đồng hồ\" nhé!", null);
                    }
                    return;
                }
            }

            // ===== 4. EXPLICIT PRICE QUERIES =====
            {
                double[] priceRange = extractPriceRange(msgLower);
                if (priceRange != null) {
                    double minPrice = priceRange[0];
                    double maxPrice = priceRange[1];

                    List<Product> filtered = allProducts.stream()
                            .filter(p -> p.getPrice() >= minPrice && p.getPrice() <= maxPrice)
                            .sorted(Comparator.comparingDouble(Product::getPrice))
                            .limit(4).collect(Collectors.toList());

                    if (!filtered.isEmpty()) {
                        String rangeText = "";
                        if (minPrice > 0 && maxPrice < Double.MAX_VALUE) {
                            rangeText = "từ " + formatPriceShort(minPrice) + " đến " + formatPriceShort(maxPrice);
                        } else if (maxPrice < Double.MAX_VALUE) {
                            rangeText = "dưới " + formatPriceShort(maxPrice);
                        } else {
                            rangeText = "trên " + formatPriceShort(minPrice);
                        }
                        sendReply(response, "💰 Đồng hồ " + rangeText + ":", filtered);
                    } else {
                        sendReply(response, "😔 Không tìm thấy sản phẩm trong khoảng giá này. Bạn thử khoảng giá khác nhé!", null);
                    }
                    return;
                }
            }

            // ===== 5. SALE / DISCOUNT =====
            if (containsAny(msgLower, "sale", "giảm giá", "khuyến mãi", "đang sale", "discount", "giảm", "khuyến mại", "ưu đãi", "giá tốt")) {
                List<Product> saleProducts = allProducts.stream()
                        .filter(p -> p.getOriginalPrice() > p.getPrice())
                        .sorted((a, b) -> Integer.compare(b.getDiscountPercentage(), a.getDiscountPercentage()))
                        .limit(4).collect(Collectors.toList());
                if (!saleProducts.isEmpty()) {
                    StringBuilder reply = new StringBuilder("🔥 Đang có " + saleProducts.size() + " sản phẩm giảm giá tại " + SHOP_NAME + ":");
                    for (Product p : saleProducts) {
                        reply.append("\\n• ").append(p.getBrand()).append(" ").append(p.getName())
                             .append(" - Giảm ").append(p.getDiscountPercentage()).append("% còn ")
                             .append(vnFormat.format(p.getPrice())).append(" VND");
                    }
                    reply.append("\\n\\nNhấn vào sản phẩm để xem chi tiết!");
                    sendReply(response, reply.toString(), saleProducts);
                } else {
                    sendReply(response, "Hiện tại chưa có sản phẩm nào đang sale. Bạn hãy ghé lại sau nhé! 😊", null);
                }
                return;
            }

            // ===== 6. CHEAPEST / MOST EXPENSIVE =====
            if (containsAny(msgLower, "rẻ nhất", "giá rẻ", "cheapest", "thấp nhất", "giá thấp")) {
                List<Product> cheapest = allProducts.stream()
                        .sorted(Comparator.comparingDouble(Product::getPrice))
                        .limit(4).collect(Collectors.toList());
                StringBuilder reply = new StringBuilder("💰 Top sản phẩm giá tốt nhất tại " + SHOP_NAME + ":");
                for (Product p : cheapest) {
                    reply.append("\\n• ").append(p.getBrand()).append(" ").append(p.getName())
                         .append(" - ").append(vnFormat.format(p.getPrice())).append(" VND")
                         .append(" (").append(p.getMachineType()).append(", dây ").append(p.getMaterial()).append(")");
                }
                sendReply(response, reply.toString(), cheapest);
                return;
            }

            if (containsAny(msgLower, "đắt nhất", "cao nhất", "giá cao", "expensive", "premium", "sang nhất", "luxury", "cao cấp")) {
                List<Product> expensive = allProducts.stream()
                        .sorted((a, b) -> Double.compare(b.getPrice(), a.getPrice()))
                        .limit(4).collect(Collectors.toList());
                StringBuilder reply = new StringBuilder("👑 Top sản phẩm cao cấp nhất tại " + SHOP_NAME + ":");
                for (Product p : expensive) {
                    reply.append("\\n• ").append(p.getBrand()).append(" ").append(p.getName())
                         .append(" - ").append(vnFormat.format(p.getPrice())).append(" VND")
                         .append(" (").append(p.getMachineType()).append(", dây ").append(p.getMaterial()).append(")");
                }
                sendReply(response, reply.toString(), expensive);
                return;
            }

            // ===== 7. CATEGORY QUERIES =====
            String categoryHint = detectCategory(msgLower);
            if (categoryHint != null) {
                int catId = getCategoryId(categoryHint);
                String catName = getCategoryDisplayName(categoryHint);
                String catIcon = getCategoryIcon(categoryHint);

                List<Product> catProducts = allProducts.stream()
                        .filter(p -> p.getCategoryId() == catId)
                        .collect(Collectors.toList());

                if (!catProducts.isEmpty()) {
                    StringBuilder reply = new StringBuilder(catIcon + " Bộ sưu tập đồng hồ " + catName + " (" + catProducts.size() + " sản phẩm):");
                    List<Product> shown = catProducts.stream().limit(4).collect(Collectors.toList());
                    for (Product p : shown) {
                        reply.append("\\n• ").append(p.getBrand()).append(" ").append(p.getName())
                             .append(" - ").append(vnFormat.format(p.getPrice())).append(" VND");
                        if (p.getOriginalPrice() > p.getPrice()) {
                            reply.append(" (Sale ").append(p.getDiscountPercentage()).append("%)");
                        }
                    }
                    if (catProducts.size() > 4) {
                        reply.append("\\n\\n...và ").append(catProducts.size() - 4).append(" sản phẩm khác. Xem tất cả tại menu \"").append(catName).append("\" trên thanh điều hướng!");
                    }
                    sendReply(response, reply.toString(), shown);
                } else {
                    sendReply(response, "Hiện chưa có sản phẩm đồng hồ " + catName + " nào. Bạn quay lại sau nhé!", null);
                }
                return;
            }

            // ===== 8. MACHINE TYPE =====
            String machineHint = detectMachineType(msgLower);
            if (machineHint != null) {
                String displayName = "Mechanical".equalsIgnoreCase(machineHint) ? "Cơ (Mechanical)" : "Quartz (Pin)";
                String icon = "Mechanical".equalsIgnoreCase(machineHint) ? "⚙️" : "🔋";

                List<Product> machineProducts = allProducts.stream()
                        .filter(p -> machineHint.equalsIgnoreCase(p.getMachineType()))
                        .collect(Collectors.toList());

                if (!machineProducts.isEmpty()) {
                    StringBuilder reply = new StringBuilder(icon + " Đồng hồ " + displayName + " (" + machineProducts.size() + " sản phẩm):");
                    List<Product> shown = machineProducts.stream().limit(4).collect(Collectors.toList());
                    for (Product p : shown) {
                        reply.append("\\n• ").append(p.getBrand()).append(" ").append(p.getName())
                             .append(" - ").append(vnFormat.format(p.getPrice())).append(" VND")
                             .append(" (dây ").append(p.getMaterial()).append(")");
                    }
                    if ("Mechanical".equalsIgnoreCase(machineHint)) {
                        reply.append("\\n\\n💡 Đồng hồ cơ hoạt động bằng bộ máy lò xo tinh xảo, không cần pin. Phù hợp cho người yêu thích sự sang trọng và nghệ thuật chế tác.");
                    } else {
                        reply.append("\\n\\n💡 Đồng hồ Quartz chạy pin chính xác cao, ít bảo trì. Phù hợp cho người thực dụng và yêu thích sự tiện lợi.");
                    }
                    sendReply(response, reply.toString(), shown);
                } else {
                    sendReply(response, "Hiện chưa có đồng hồ " + displayName + " nào.", null);
                }
                return;
            }

            // ===== 9. MATERIAL =====
            String materialHint = detectMaterial(msgLower);
            if (materialHint != null) {
                String displayName = "Leather".equalsIgnoreCase(materialHint) ? "dây da" : "dây kim loại";
                String icon = "Leather".equalsIgnoreCase(materialHint) ? "🟤" : "⚪";

                List<Product> matProducts = allProducts.stream()
                        .filter(p -> materialHint.equalsIgnoreCase(p.getMaterial()))
                        .collect(Collectors.toList());

                if (!matProducts.isEmpty()) {
                    StringBuilder reply = new StringBuilder(icon + " Đồng hồ " + displayName + " (" + matProducts.size() + " sản phẩm):");
                    List<Product> shown = matProducts.stream().limit(4).collect(Collectors.toList());
                    for (Product p : shown) {
                        reply.append("\\n• ").append(p.getBrand()).append(" ").append(p.getName())
                             .append(" - ").append(vnFormat.format(p.getPrice())).append(" VND")
                             .append(" (").append(p.getMachineType()).append(")");
                    }
                    if ("Leather".equalsIgnoreCase(materialHint)) {
                        reply.append("\\n\\n💡 Dây da mang lại cảm giác thanh lịch, cổ điển. Phù hợp với trang phục lịch sự, công sở.");
                    } else {
                        reply.append("\\n\\n💡 Dây kim loại bền bỉ, hiện đại, chống nước tốt. Phù hợp mọi hoàn cảnh từ thể thao đến công sở.");
                    }
                    sendReply(response, reply.toString(), shown);
                } else {
                    sendReply(response, "Hiện chưa có đồng hồ " + displayName + " nào.", null);
                }
                return;
            }

            // ===== 10. BRAND / PRODUCT NAME SEARCH =====
            List<Product> matchedProducts = new ArrayList<>();
            // Try matching brand first (exact brand match takes priority)
            for (Product p : allProducts) {
                if (msgLower.contains(p.getBrand().toLowerCase())) {
                    matchedProducts.add(p);
                }
            }
            // If no brand match, try product name
            if (matchedProducts.isEmpty()) {
                for (Product p : allProducts) {
                    if (msgLower.contains(p.getName().toLowerCase()) || p.getName().toLowerCase().contains(msgLower)) {
                        matchedProducts.add(p);
                    }
                }
            }

            if (!matchedProducts.isEmpty()) {
                List<Product> shown = matchedProducts.stream().limit(4).collect(Collectors.toList());
                String brand = shown.get(0).getBrand();
                boolean sameBrand = shown.stream().allMatch(p -> p.getBrand().equalsIgnoreCase(brand));

                StringBuilder reply = new StringBuilder();
                if (sameBrand) {
                    reply.append("🔍 Thương hiệu ").append(brand.toUpperCase()).append(" tại ").append(SHOP_NAME)
                         .append(" (").append(matchedProducts.size()).append(" sản phẩm):");
                } else {
                    reply.append("🔍 Kết quả tìm kiếm:");
                }

                for (Product p : shown) {
                    reply.append("\\n\\n• ").append(p.getBrand()).append(" ").append(p.getName())
                         .append("\\n   Giá: ").append(vnFormat.format(p.getPrice())).append(" VND");
                    if (p.getOriginalPrice() > p.getPrice()) {
                        reply.append(" (giảm ").append(p.getDiscountPercentage()).append("%)");
                    }
                    reply.append("\\n   Loại: ").append(p.getMachineType()).append(" | Dây: ").append(p.getMaterial());
                    if (p.getDescription() != null && !p.getDescription().isEmpty()) {
                        reply.append("\\n   ").append(p.getDescription());
                    }
                }
                reply.append("\\n\\n👉 Nhấn vào sản phẩm để xem chi tiết và mua hàng!");
                sendReply(response, reply.toString(), shown);
                return;
            }

            // ===== 11. PRODUCT COUNT =====
            if (containsAny(msgLower, "bao nhiêu sản phẩm", "có bao nhiêu", "tổng sản phẩm", "how many")) {
                long menCount = allProducts.stream().filter(p -> p.getCategoryId() == 1).count();
                long womenCount = allProducts.stream().filter(p -> p.getCategoryId() == 2).count();
                long coupleCount = allProducts.stream().filter(p -> p.getCategoryId() == 3).count();
                long accCount = allProducts.stream().filter(p -> p.getCategoryId() == 4).count();
                long saleCount = allProducts.stream().filter(p -> p.getOriginalPrice() > p.getPrice()).count();

                String reply = "📊 Hiện tại " + SHOP_NAME + " đang có tổng cộng " + allProducts.size() + " sản phẩm:"
                        + "\\n• Đồng hồ Nam: " + menCount + " sản phẩm"
                        + "\\n• Đồng hồ Nữ: " + womenCount + " sản phẩm"
                        + "\\n• Đồng hồ Cặp đôi: " + coupleCount + " sản phẩm"
                        + "\\n• Phụ kiện: " + accCount + " sản phẩm"
                        + "\\n• Đang giảm giá: " + saleCount + " sản phẩm"
                        + "\\n\\nBạn muốn xem loại nào? 😊";
                sendReply(response, reply, null);
                return;
            }

            // ===== 12. GENERAL "SHOW PRODUCTS" =====
            if (containsAny(msgLower, "có gì", "sản phẩm", "xem hàng", "đồng hồ", "watch", "product", "show", "xem tất cả", "tất cả")) {
                List<Product> featured = allProducts.stream().limit(4).collect(Collectors.toList());
                StringBuilder reply = new StringBuilder("✨ Một số sản phẩm nổi bật tại " + SHOP_NAME + " (" + allProducts.size() + " sản phẩm):");
                for (Product p : featured) {
                    reply.append("\\n• ").append(p.getBrand()).append(" ").append(p.getName())
                         .append(" - ").append(vnFormat.format(p.getPrice())).append(" VND");
                }
                reply.append("\\n\\nBạn có thể hỏi mình theo hãng (Rolex, Omega...), theo giá (dưới 10 triệu), hoặc theo loại (đồng hồ nam, nữ, cơ, quartz)!");
                sendReply(response, reply.toString(), featured);
                return;
            }

            // ===== 13. COMPARISON / DIFF =====
            if (containsAny(msgLower, "so sánh", "khác nhau", "compare", "khác gì", "hơn gì")) {
                if (containsAny(msgLower, "cơ", "quartz", "mechanical")) {
                    sendReply(response, "⚙️ So sánh Đồng hồ Cơ vs Quartz:"
                            + "\\n\\n🔧 Đồng hồ Cơ (Mechanical):"
                            + "\\n• Hoạt động bằng bộ máy lò xo tinh xảo"
                            + "\\n• Không cần pin, tự lên cót hoặc lên cót tay"
                            + "\\n• Giá thường cao hơn, thể hiện đẳng cấp"
                            + "\\n• Cần bảo trì định kỳ 3-5 năm/lần"
                            + "\\n\\n🔋 Đồng hồ Quartz:"
                            + "\\n• Chạy bằng pin, chính xác cực cao"
                            + "\\n• Giá phải chăng hơn, ít bảo trì"
                            + "\\n• Thay pin mỗi 2-3 năm"
                            + "\\n• Phù hợp sử dụng hàng ngày"
                            + "\\n\\n👉 Bạn muốn xem đồng hồ cơ hay quartz?", null);
                } else if (containsAny(msgLower, "da", "kim loại", "metal", "leather")) {
                    sendReply(response, "🟤 So sánh dây Da vs Kim loại:"
                            + "\\n\\n👜 Dây Da (Leather):"
                            + "\\n• Sang trọng, cổ điển, thanh lịch"
                            + "\\n• Nhẹ, thoải mái khi đeo"
                            + "\\n• Phù hợp trang phục lịch sự, công sở"
                            + "\\n• Cần thay dây sau 1-2 năm"
                            + "\\n\\n⚪ Dây Kim loại (Metal):"
                            + "\\n• Bền bỉ, hiện đại, chống nước tốt"
                            + "\\n• Nặng hơn nhưng rất đẳng cấp"
                            + "\\n• Phù hợp mọi hoàn cảnh"
                            + "\\n• Tuổi thọ rất cao, ít bảo trì"
                            + "\\n\\n👉 Bạn thích kiểu nào?", null);
                } else {
                    sendReply(response, "🤔 Bạn muốn so sánh gì? Mình có thể giúp so sánh:"
                            + "\\n• Đồng hồ cơ vs quartz"
                            + "\\n• Dây da vs dây kim loại"
                            + "\\n• Hoặc 2 sản phẩm cụ thể (dùng tính năng So sánh trên website)", null);
                }
                return;
            }

            // ===== 14. HOW TO BUY / ORDER =====
            if (containsAny(msgLower, "mua", "đặt hàng", "order", "mua hàng", "cách mua", "mua như thế nào", "đặt")) {
                sendReply(response, "🛒 Cách mua hàng tại " + SHOP_NAME + ":"
                        + "\\n\\n1️⃣ Chọn sản phẩm yêu thích"
                        + "\\n2️⃣ Nhấn \"BUY NOW\" hoặc \"DETAIL\" để xem chi tiết"
                        + "\\n3️⃣ Thêm vào giỏ hàng"
                        + "\\n4️⃣ Vào giỏ hàng, kiểm tra và nhấn \"Checkout\""
                        + "\\n5️⃣ Điền thông tin giao hàng và xác nhận"
                        + "\\n\\n💳 Thanh toán: COD / Chuyển khoản / Visa / Trả góp 0%"
                        + "\\n🚚 Freeship đơn từ " + FREE_SHIP_THRESHOLD
                        + "\\n📞 Cần hỗ trợ? Gọi " + HOTLINE, null);
                return;
            }

            // ===== 15. THANK YOU =====
            if (containsAny(msgLower, "cảm ơn", "thank", "thanks", "tks", "cám ơn")) {
                sendReply(response, getThankYouResponse(), null);
                return;
            }

            // ===== 16. GOODBYE =====
            if (containsAny(msgLower, "bye", "tạm biệt", "goodbye", "bai bai", "bái bai")) {
                sendReply(response, "👋 Tạm biệt bạn! Hẹn gặp lại tại " + SHOP_NAME + "! Chúc bạn một ngày tốt lành! 🌟", null);
                return;
            }

            // ===== 17. FALLBACK – LAST RESORT KEYWORD SEARCH =====
            // Try to find any product that partially matches any word in the message
            String[] words = msgLower.split("\\s+");
            List<Product> lastResortMatch = new ArrayList<>();
            for (String word : words) {
                if (word.length() < 3) continue; // Skip short words
                for (Product p : allProducts) {
                    if ((p.getName().toLowerCase().contains(word) || p.getBrand().toLowerCase().contains(word))
                            && !lastResortMatch.contains(p)) {
                        lastResortMatch.add(p);
                    }
                }
            }

            if (!lastResortMatch.isEmpty()) {
                List<Product> shown = lastResortMatch.stream().limit(4).collect(Collectors.toList());
                StringBuilder reply = new StringBuilder("🔍 Mình tìm thấy một số sản phẩm có thể liên quan:");
                for (Product p : shown) {
                    reply.append("\\n• ").append(p.getBrand()).append(" ").append(p.getName())
                         .append(" - ").append(vnFormat.format(p.getPrice())).append(" VND");
                }
                reply.append("\\n\\nNếu không phải ý bạn, hãy thử mô tả rõ hơn nhé! 😊");
                sendReply(response, reply.toString(), shown);
                return;
            }

            // ===== 18. TRULY UNRELATED =====
            sendReply(response, getUnrelatedResponse(), null);

        } catch (Exception e) {
            e.printStackTrace();
            sendReply(response, "Xin lỗi, mình gặp lỗi rồi 😅. Bạn thử lại sau hoặc gọi hotline " + HOTLINE + "!", null);
        }
    }

    // ==================== SMART PARSING HELPERS ====================

    /**
     * Extract a price range from the message.
     * Handles: "dưới 20 triệu", "trên 10 triệu", "từ 5 đến 15 triệu",
     * "tầm 10 triệu", "khoảng 8tr", "20 triệu trở lại", "budget 15m"
     */
    private double[] extractPriceRange(String msg) {
        List<Double> prices = new ArrayList<>();

        // Find all price mentions (e.g. "20 triệu", "10tr", "5m")
        Matcher m = PRICE_NUMBER_PATTERN.matcher(msg);
        while (m.find()) {
            try {
                double val = Double.parseDouble(m.group(1).replace(",", "."));
                prices.add(val * 1_000_000);
            } catch (NumberFormatException ignored) {}
        }

        // Try plain large numbers (e.g., "20000000")
        if (prices.isEmpty()) {
            Matcher m2 = PRICE_PLAIN_PATTERN.matcher(msg);
            while (m2.find()) {
                try {
                    prices.add(Double.parseDouble(m2.group(1)));
                } catch (NumberFormatException ignored) {}
            }
        }

        if (prices.isEmpty()) return null;

        double minPrice = 0;
        double maxPrice = Double.MAX_VALUE;

        if (prices.size() >= 2) {
            // Range: "từ X đến Y"
            Collections.sort(prices);
            minPrice = prices.get(0);
            maxPrice = prices.get(prices.size() - 1);
        } else {
            double price = prices.get(0);
            if (containsAny(msg, "dưới", "under", "below", "trở lại", "trở xuống", "tối đa", "max", "không quá", "chưa đến")) {
                maxPrice = price;
            } else if (containsAny(msg, "trên", "over", "above", "từ", "trở lên", "tối thiểu", "min", "ít nhất")) {
                // Check if it's really "từ X đến" without second number
                if (containsAny(msg, "đến", "tới")) {
                    // Incomplete range, treat as max
                    maxPrice = price;
                } else {
                    minPrice = price;
                }
            } else if (containsAny(msg, "tầm", "khoảng", "around", "about", "approximately", "cỡ")) {
                // ±20% range
                minPrice = price * 0.8;
                maxPrice = price * 1.2;
            } else {
                // Default: treat as max budget
                maxPrice = price;
            }
        }

        return new double[]{minPrice, maxPrice};
    }

    private String detectCategory(String msg) {
        if (containsAny(msg, "đồng hồ nam", "cho nam", "nam giới", "men", "con trai", "đàn ông")) return "men";
        if (containsAny(msg, "đồng hồ nữ", "cho nữ", "nữ giới", "women", "con gái", "phụ nữ", "lady")) return "women";
        if (containsAny(msg, "cặp đôi", "couple", "đôi", "cặp", "tình nhân", "valentine")) return "couple";
        if (containsAny(msg, "phụ kiện", "accessories", "dây đeo", "strap", "hộp", "box")) return "accessories";
        return null;
    }

    private int getCategoryId(String cat) {
        switch (cat) { case "men": return 1; case "women": return 2; case "couple": return 3; case "accessories": return 4; default: return 0; }
    }

    private String getCategoryDisplayName(String cat) {
        switch (cat) { case "men": return "Nam"; case "women": return "Nữ"; case "couple": return "Cặp đôi"; case "accessories": return "Phụ kiện"; default: return ""; }
    }

    private String getCategoryIcon(String cat) {
        switch (cat) { case "men": return "⌚"; case "women": return "💎"; case "couple": return "💕"; case "accessories": return "🎒"; default: return "🔍"; }
    }

    private String detectMachineType(String msg) {
        if (containsAny(msg, "cơ", "mechanical", "automatic", "máy cơ", "tự động")) return "Mechanical";
        if (containsAny(msg, "quartz", "pin", "máy pin", "thạch anh", "điện tử")) return "Quartz";
        return null;
    }

    private String detectMaterial(String msg) {
        if (containsAny(msg, "dây da", "leather", "da thật", "da bò")) return "Leather";
        if (containsAny(msg, "kim loại", "metal", "thép", "inox", "dây kim loại", "thép không gỉ", "stainless")) return "Metal";
        return null;
    }

    private String formatPriceShort(double price) {
        if (price >= 1_000_000) {
            double millions = price / 1_000_000;
            if (millions == (long) millions) {
                return (long) millions + " triệu VND";
            }
            return String.format("%.1f triệu VND", millions);
        }
        return vnFormat.format(price) + " VND";
    }

    // ==================== COMMON HELPERS ====================

    private String extractJsonValue(String json, String key) {
        String searchKey = "\"" + key + "\"";
        int keyIndex = json.indexOf(searchKey);
        if (keyIndex == -1) return "";
        int colonIndex = json.indexOf(":", keyIndex + searchKey.length());
        if (colonIndex == -1) return "";
        int startQuote = json.indexOf("\"", colonIndex + 1);
        if (startQuote == -1) return "";
        int endQuote = startQuote + 1;
        while (endQuote < json.length()) {
            if (json.charAt(endQuote) == '"' && json.charAt(endQuote - 1) != '\\') break;
            endQuote++;
        }
        if (endQuote >= json.length()) return "";
        return json.substring(startQuote + 1, endQuote)
                .replace("\\\"", "\"")
                .replace("\\\\", "\\");
    }

    private void sendReply(HttpServletResponse response, String reply, List<Product> products)
            throws IOException {
        StringBuilder json = new StringBuilder();
        json.append("{\"reply\":").append(escapeJsonString(reply));

        if (products != null && !products.isEmpty()) {
            json.append(",\"products\":[");
            for (int i = 0; i < products.size(); i++) {
                Product p = products.get(i);
                if (i > 0) json.append(",");
                json.append("{");
                json.append("\"id\":").append(p.getId());
                json.append(",\"name\":").append(escapeJsonString(p.getName()));
                json.append(",\"brand\":").append(escapeJsonString(p.getBrand()));
                json.append(",\"price\":").append(p.getPrice());
                json.append(",\"priceFormatted\":").append(escapeJsonString(vnFormat.format(p.getPrice()) + " VND"));
                json.append(",\"originalPrice\":").append(p.getOriginalPrice());
                if (p.getOriginalPrice() > p.getPrice()) {
                    json.append(",\"originalPriceFormatted\":").append(escapeJsonString(vnFormat.format(p.getOriginalPrice()) + " VND"));
                    json.append(",\"discount\":").append(p.getDiscountPercentage());
                }
                json.append(",\"imageUrl\":").append(escapeJsonString(p.getImageUrl()));
                json.append(",\"machineType\":").append(escapeJsonString(p.getMachineType()));
                json.append(",\"material\":").append(escapeJsonString(p.getMaterial()));
                json.append("}");
            }
            json.append("]");
        }
        json.append("}");

        PrintWriter out = response.getWriter();
        out.print(json.toString());
        out.flush();
    }

    private String escapeJsonString(String value) {
        if (value == null) return "null";
        StringBuilder sb = new StringBuilder("\"");
        for (char c : value.toCharArray()) {
            switch (c) {
                case '\\': sb.append("\\\\"); break;
                case '"': sb.append("\\\""); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        sb.append("\"");
        return sb.toString();
    }

    private boolean containsAny(String text, String... keywords) {
        for (String kw : keywords) {
            if (text.contains(kw)) return true;
        }
        return false;
    }

    private boolean isGreeting(String msg) {
        return containsAny(msg, "xin chào", "hello", "hi ", "hey", "chào", "alo", "helu", "halo")
                || msg.equals("hi") || msg.equals("hey") || msg.equals("yo");
    }

    private String getGreetingResponse() {
        String[] responses = {
            "Xin chào! 👋 Chào mừng bạn đến với " + SHOP_NAME + "! Mình có thể giúp bạn:"
                + "\\n• 🔍 Tìm đồng hồ theo hãng, giá, loại máy"
                + "\\n• 💰 Tư vấn theo ngân sách"
                + "\\n• 🔥 Xem sản phẩm đang sale"
                + "\\n• 📞 Thông tin shop, bảo hành, giao hàng"
                + "\\n\\nBạn cần gì, cứ hỏi mình nhé! 😊",
            "Hello! 🌟 Rất vui được hỗ trợ bạn tại " + SHOP_NAME + "! Bạn đang tìm kiếm đồng hồ gì? Hãy cho mình biết ngân sách, sở thích để mình tư vấn chính xác nhất nhé! ⌚",
        };
        return responses[new Random().nextInt(responses.length)];
    }

    private String getThankYouResponse() {
        String[] responses = {
            "🥰 Không có chi! Rất vui được giúp bạn. Nếu cần tư vấn thêm cứ hỏi mình nhé!",
            "😊 Cảm ơn bạn đã tin tưởng " + SHOP_NAME + "! Chúc bạn mua sắm vui vẻ!",
            "💖 Dạ không có gì ạ! Mình luôn sẵn sàng hỗ trợ bạn!"
        };
        return responses[new Random().nextInt(responses.length)];
    }

    private String getShopInfoReply(String msg) {
        if (containsAny(msg, "hotline", "số điện thoại", "liên hệ", "contact", "gọi", "phone")) {
            return "📞 Hotline hỗ trợ: " + HOTLINE
                    + "\\n⏰ Thời gian: 8:00 - 22:00 hàng ngày"
                    + "\\n📧 Email: support@shopwatch.vn"
                    + "\\n💬 Hoặc chat trực tiếp với mình tại đây!";
        }
        if (containsAny(msg, "ship", "giao hàng", "vận chuyển", "shipping", "phí ship", "freeship", "phí giao")) {
            return "🚚 Chính sách giao hàng " + SHOP_NAME + ":"
                    + "\\n\\n✅ MIỄN PHÍ giao hàng cho đơn từ " + FREE_SHIP_THRESHOLD
                    + "\\n📍 Nội thành HCM & Hà Nội: giao trong 24h"
                    + "\\n🏙️ Các tỉnh thành khác: 2-5 ngày"
                    + "\\n📦 Đóng gói cẩn thận, bảo hiểm hàng hóa"
                    + "\\n💰 Đơn dưới 5 triệu: phí ship 30.000 VND";
        }
        if (containsAny(msg, "bảo hành", "warranty", "đổi trả", "return", "sửa chữa")) {
            return "🛡️ Chính sách bảo hành " + SHOP_NAME + ":"
                    + "\\n\\n✅ Bảo hành chính hãng 12-24 tháng"
                    + "\\n🔄 Đổi trả trong 7 ngày nếu lỗi nhà sản xuất"
                    + "\\n🔧 Hỗ trợ kiểm tra, vệ sinh miễn phí trọn đời"
                    + "\\n⚙️ Sửa chữa nhanh trong 3-5 ngày"
                    + "\\n📋 Giữ hóa đơn để được bảo hành chính hãng";
        }
        if (containsAny(msg, "showroom", "cửa hàng", "store", "địa chỉ", "ở đâu", "address")) {
            return "📍 Hệ thống Showroom " + SHOP_NAME + ":"
                    + "\\n\\n🏬 HCM: 123 Nguyễn Huệ, Quận 1"
                    + "\\n🏬 Hà Nội: 456 Tràng Tiền, Hoàn Kiếm"
                    + "\\n🏬 Đà Nẵng: 789 Bạch Đằng, Hải Châu"
                    + "\\n\\n⏰ Giờ mở cửa: 9:00 - 21:30 hàng ngày"
                    + "\\n🅿️ Bãi xe miễn phí cho khách hàng";
        }
        if (containsAny(msg, "thanh toán", "payment", "trả góp", "installment", "cod")) {
            return "💳 Phương thức thanh toán:"
                    + "\\n\\n💵 COD – Thanh toán khi nhận hàng"
                    + "\\n🏦 Chuyển khoản ngân hàng"
                    + "\\n💳 Visa / Mastercard / JCB"
                    + "\\n📱 Ví điện tử (Momo, ZaloPay, VNPay)"
                    + "\\n🔄 Trả góp 0% qua thẻ tín dụng (đơn từ 3 triệu)"
                    + "\\n\\n🔒 Mọi giao dịch đều được bảo mật!";
        }
        if (containsAny(msg, "giờ mở cửa", "mấy giờ", "opening", "giờ làm việc", "khi nào mở")) {
            return "⏰ " + SHOP_NAME + " mở cửa:"
                    + "\\n• Thứ 2 - Chủ nhật: 9:00 - 21:30"
                    + "\\n• Ngày lễ: bình thường"
                    + "\\n• Online: 24/7 tại website!";
        }
        return null;
    }

    private String getUnrelatedResponse() {
        String[] responses = {
            "🤔 Mình chưa hiểu rõ ý bạn lắm. Bạn có thể thử hỏi mình:"
                + "\\n\\n• \"Tư vấn đồng hồ dưới 15 triệu\""
                + "\\n• \"Đồng hồ Omega\""
                + "\\n• \"Sản phẩm đang sale\""
                + "\\n• \"So sánh đồng hồ cơ và quartz\""
                + "\\n• \"Chính sách bảo hành\""
                + "\\n\\nHoặc mô tả chi tiết hơn để mình hỗ trợ bạn nhé! 😊",
            "😊 Câu hỏi của bạn nằm ngoài chuyên môn về đồng hồ của mình rồi! Nhưng mình rất giỏi tìm đồng hồ đấy 😄"
                + "\\nHãy thử: \"Tư vấn đồng hồ nam tầm 10 triệu\" hoặc hỏi bất cứ gì về sản phẩm, chính sách shop nhé!"
        };
        return responses[new Random().nextInt(responses.length)];
    }
}
