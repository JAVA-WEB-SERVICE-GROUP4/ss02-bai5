package com.example.thanden.service;

import com.example.thanden.dto.*;
import com.example.thanden.exception.ForbiddenWishException;
import com.example.thanden.exception.InvalidWishRequestException;
import com.example.thanden.exception.NotFoundException;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;

@Service
public class GenieService {

    private static final int MAX_WISHES = 3;

    private final AtomicInteger usedWishes = new AtomicInteger(0);
    private final AtomicLong itemId = new AtomicLong(1);

    private final Map<Long, MagicItem> items = new ConcurrentHashMap<>();
    private final HistoryService historyService;

    private final Set<String> validStatuses = Set.of(
            "CREATED",
            "ACTIVATED",
            "SLEEPING",
            "COMPLETED"
    );

    public GenieService(HistoryService historyService) {
        this.historyService = historyService;
    }

    public WishResponse createMagicItem(CreateItemRequest request) {
        String endpoint = "POST /api/than-den/wishes/items";
        String summary = "name=" + request.name() + ", type=" + request.type();

        validateForbiddenWish(
                request.name() + " " + request.description(),
                endpoint,
                "CREATE_MAGIC_ITEM",
                summary
        );

        useOneWishOrThrow(endpoint, "CREATE_MAGIC_ITEM", summary);

        Long id = itemId.getAndIncrement();

        MagicItem item = new MagicItem(
                id,
                request.name(),
                request.type(),
                request.description(),
                "CREATED"
        );

        items.put(id, item);

        historyService.addHistory(
                endpoint,
                "CREATE_MAGIC_ITEM",
                "FULFILLED",
                "Thần đèn đã tạo vật phẩm phép thuật thành công.",
                summary
        );

        return new WishResponse(
                "Điều ước đã được thực hiện: vật phẩm phép thuật đã được tạo.",
                usedWishes.get(),
                getRemainingWishes(),
                item
        );
    }

    public WishResponse updateItemStatus(Long id, UpdateItemStatusRequest request) {
        String endpoint = "PATCH /api/than-den/wishes/items/" + id + "/status";
        String summary = "itemId=" + id + ", status=" + request.status();

        MagicItem existingItem = items.get(id);

        if (existingItem == null) {
            historyService.addHistory(
                    endpoint,
                    "UPDATE_ITEM_STATUS",
                    "REJECTED",
                    "Không tìm thấy vật phẩm có id = " + id,
                    summary
            );

            throw new NotFoundException("Không tìm thấy vật phẩm có id = " + id);
        }

        String newStatus = request.status().toUpperCase();

        if (!validStatuses.contains(newStatus)) {
            historyService.addHistory(
                    endpoint,
                    "UPDATE_ITEM_STATUS",
                    "REJECTED",
                    "Trạng thái không hợp lệ. Chỉ chấp nhận CREATED, ACTIVATED, SLEEPING, COMPLETED.",
                    summary
            );

            throw new InvalidWishRequestException(
                    "Trạng thái không hợp lệ. Chỉ chấp nhận: CREATED, ACTIVATED, SLEEPING, COMPLETED."
            );
        }

        useOneWishOrThrow(endpoint, "UPDATE_ITEM_STATUS", summary);

        MagicItem updatedItem = new MagicItem(
                existingItem.id(),
                existingItem.name(),
                existingItem.type(),
                existingItem.description(),
                newStatus
        );

        items.put(id, updatedItem);

        historyService.addHistory(
                endpoint,
                "UPDATE_ITEM_STATUS",
                "FULFILLED",
                "Thần đèn đã thay đổi trạng thái vật phẩm.",
                summary
        );

        return new WishResponse(
                "Điều ước đã được thực hiện: trạng thái vật phẩm đã được cập nhật.",
                usedWishes.get(),
                getRemainingWishes(),
                updatedItem
        );
    }

    public WishResponse giveCareerAdvice(CareerAdviceRequest request) {
        String endpoint = "POST /api/than-den/wishes/career-advice";
        String summary = "goal=" + request.goal() + ", currentSkill=" + request.currentSkill();

        validateForbiddenWish(
                request.goal() + " " + request.currentSkill(),
                endpoint,
                "CAREER_ADVICE",
                summary
        );

        useOneWishOrThrow(endpoint, "CAREER_ADVICE", summary);

        String skill = request.currentSkill() == null || request.currentSkill().isBlank()
                ? "kiến thức nền tảng"
                : request.currentSkill();

        String advice = "Thần đèn không thể làm bạn giàu có ngay lập tức, "
                + "nhưng có thể giúp bạn tiến gần hơn đến mục tiêu: "
                + request.goal()
                + ". Hãy tập trung cải thiện "
                + skill
                + ", xây dựng 2-3 dự án thực tế, luyện phỏng vấn và cập nhật CV trên các nền tảng tuyển dụng.";

        Map<String, Object> data = Map.of(
                "goal", request.goal(),
                "advice", advice
        );

        historyService.addHistory(
                endpoint,
                "CAREER_ADVICE",
                "FULFILLED",
                "Thần đèn đã đưa ra lời khuyên nghề nghiệp.",
                summary
        );

        return new WishResponse(
                "Điều ước đã được thực hiện: thần đèn đã đưa ra lời khuyên.",
                usedWishes.get(),
                getRemainingWishes(),
                data
        );
    }

    public GenieStatus getStatus() {
        return new GenieStatus(
                MAX_WISHES,
                usedWishes.get(),
                getRemainingWishes()
        );
    }

    public int getRemainingWishes() {
        return Math.max(0, MAX_WISHES - usedWishes.get());
    }

    private synchronized void useOneWishOrThrow(
            String endpoint,
            String wishType,
            String requestSummary
    ) {
        if (usedWishes.get() >= MAX_WISHES) {
            historyService.addHistory(
                    endpoint,
                    wishType,
                    "REJECTED",
                    "Thần đèn đã hết lượt ước!",
                    requestSummary
            );

            throw new ForbiddenWishException("Thần đèn đã hết lượt ước!");
        }

        usedWishes.incrementAndGet();
    }

    private void validateForbiddenWish(
            String content,
            String endpoint,
            String wishType,
            String requestSummary
    ) {
        String normalized = removeVietnameseTone(content).toLowerCase();

        boolean forbidden = normalized.contains("uoc them dieu uoc")
                || normalized.contains("them dieu uoc")
                || normalized.contains("giau co")
                || normalized.contains("tien vo han")
                || normalized.contains("bat tu")
                || normalized.contains("ty phu");

        if (forbidden) {
            historyService.addHistory(
                    endpoint,
                    wishType,
                    "REJECTED",
                    "Điều ước bị từ chối vì vi phạm quy tắc nghiệp vụ.",
                    requestSummary
            );

            throw new ForbiddenWishException(
                    "Điều ước bị từ chối: thần đèn không thể thực hiện điều ước bị cấm. "
                            + "Ví dụ, thần đèn không thể làm bạn giàu có ngay lập tức, "
                            + "nhưng có thể giúp bạn tìm việc tốt hơn."
            );
        }
    }

    private String removeVietnameseTone(String text) {
        if (text == null) {
            return "";
        }

        String normalized = Normalizer.normalize(text, Normalizer.Form.NFD);
        Pattern pattern = Pattern.compile("\\p{M}");

        return pattern.matcher(normalized)
                .replaceAll("")
                .replace("đ", "d")
                .replace("Đ", "D");
    }
}