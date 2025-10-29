package com.precioscheck.comparadordeprecios.producto.dtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class VtexCommertialOfferDTO {
    // El precio de venta final (750 en el ejemplo)
    // Los nombres en el JSON de Vtex son con mayúscula inicial
    @JsonProperty("Price")
    private Double price; 
    @JsonProperty("SellingPrice")
    private Double sellingPrice;
    @JsonProperty("FullSellingPrice") 
    private Double fullSellingPrice;
    @JsonProperty("BestPrice")
    private Double bestPrice;
    @JsonProperty("IsAvailable")
    private Boolean isAvailable; 
    
    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Double getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(Double sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public Double getFullSellingPrice() {
        return fullSellingPrice;
    }

    public void setFullSellingPrice(Double fullSellingPrice) {
        this.fullSellingPrice = fullSellingPrice;
    }

    public Double getBestPrice() {
        return bestPrice;
    }

    public void setBestPrice(Double bestPrice) {
        this.bestPrice = bestPrice;
    }

    public Boolean getIsAvailable() {
        return isAvailable;
    }

    public void setIsAvailable(Boolean isAvailable) {
        this.isAvailable = isAvailable;
    }
}