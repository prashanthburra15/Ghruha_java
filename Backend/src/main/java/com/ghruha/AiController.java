package com.ghruha;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AiController {

    record PredictionInput(@NotNull Integer area, @NotNull Integer bedrooms,
                           @NotNull Integer price, @NotNull String location) {}

    record Prediction(@JsonProperty("predicted_price") int predictedPrice,
                      @JsonProperty("demand_score") int demandScore) {}

    private final PriceModel model;

    AiController(PriceModel model) {
        this.model = model;
    }

    @PostMapping("/predict")
    Prediction predict(@Valid @RequestBody PredictionInput in) {
        return new Prediction(
                model.predictPrice(in.area(), in.bedrooms()),
                model.predictDemand(in.area(), in.bedrooms(), in.price(), in.location()));
    }
}
