package com.precioscheck.comparadordeprecios.producto.dtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class VtexSellerDTO {
    private String sellerId;
    private VtexCommertialOfferDTO commertialOffer; 

    // Getters y Setters
    public VtexCommertialOfferDTO getCommertialOffer() {
        return commertialOffer;
    }

    public void setCommertialOffer(VtexCommertialOfferDTO commertialOffer) {
        this.commertialOffer = commertialOffer;
    }

    public String getSellerId() {
        return sellerId;
    }

    public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }
}
