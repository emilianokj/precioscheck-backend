package com.precioscheck.comparadordeprecios.producto.dtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

// representa la estructura de un SKU dentro del array 'items'
@JsonIgnoreProperties(ignoreUnknown = true)
public class VtexItemDTO {
    private String ean; 
    private String itemId;
    // Lista de vendedores (solo necesitamos el primero)
    private List<VtexSellerDTO> sellers;
    private List<VtexImageDTO> images; 

    public String getEan() {
        return ean;
    }

    public void setEan(String ean) {
        this.ean = ean;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public List<VtexSellerDTO> getSellers() {
        return sellers;
    }

    public void setSellers(List<VtexSellerDTO> sellers) {
        this.sellers = sellers;
    }

    public List<VtexImageDTO> getImages() {
        return images;
    }

    public void setImages(List<VtexImageDTO> images) {
        this.images = images;
    }
    
    
}