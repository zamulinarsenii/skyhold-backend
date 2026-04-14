package skyhold.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import skyhold.dto.basket.AddImagesToBasketRequest;
import skyhold.dto.images.PageResponse;
import skyhold.model.Image;
import skyhold.service.BasketService;

@Controller
@RequiredArgsConstructor
@RequestMapping("/basket")
public class BasketController {
    private final BasketService basketService;

    @PostMapping
    public ResponseEntity<Void> addImagesToBasket(@RequestHeader("Authorization") String authHeader,
                                                  @RequestBody AddImagesToBasketRequest request) {
        String token = authHeader.replace("Bearer ", "");
        basketService.addImagesToBasket(token, request.getImageIds());
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<PageResponse<Image>> getImages(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        String token = authHeader.replace("Bearer ", "");
        PageResponse<Image> pageResponse = basketService.getImages(token, page, size);
        return ResponseEntity.ok(pageResponse);
    }

    @PostMapping("/delete")
    public ResponseEntity<Void> deleteImages(@RequestHeader("Authorization") String authHeader,
                                             @RequestBody AddImagesToBasketRequest request) {
        String token = authHeader.replace("Bearer ", "");
        basketService.deleteImages(token, request.getImageIds());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/restore")
    public ResponseEntity<Void> restoreImages(@RequestHeader("Authorization") String authHeader,
                                              @RequestBody AddImagesToBasketRequest request) {
        String token = authHeader.replace("Bearer ", "");
        basketService.restoreImages(token, request.getImageIds());
        return ResponseEntity.ok().build();
    }
}
