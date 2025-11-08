package com.hackerrank.productapi.application.port.in.model;

import lombok.experimental.SuperBuilder;


@SuperBuilder
public class CreateProductCommand extends ProductCommand{


    @Override
    public Boolean isPriceRequired() {
        return true;
    }

    @Override
    public Boolean isRatingRequired() {
        return true;
    }
}
