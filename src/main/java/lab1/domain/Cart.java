package lab1.domain;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Cart {

    private Long id;
    private List<CartItem> items = new ArrayList<>();
}
