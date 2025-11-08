package com.hackerrank.productapi.application.port.in.model;

import lombok.experimental.SuperBuilder;


@SuperBuilder
public class PatchProductCommand extends ProductCommand{

    @Override
    public Boolean isPriceRequired() {
        return false;
    }

    @Override
    public Boolean isRatingRequired() {
        return false;
    }
}
