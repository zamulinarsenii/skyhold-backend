package skyhold.dto.basket;

import lombok.Data;

import java.util.List;
@Data
public class AddImagesToBasketRequest {
    private List<Long> imageIds;
}
