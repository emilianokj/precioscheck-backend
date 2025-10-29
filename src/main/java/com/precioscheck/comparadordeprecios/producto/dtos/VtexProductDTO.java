package com.precioscheck.comparadordeprecios.producto.dtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
// VtexProductDTO→items→sellers→commertialOffer→Price el camino para encontrar el precio
@JsonIgnoreProperties(ignoreUnknown = true)
public class VtexProductDTO {
    
    private String productName;
    private String brand;
    private String link; //url al producto del supermercado online
    // Propiedades IMPORTANTES que DEBES agregar:
    private String productId; 
    private String linkText;
    private List<VtexItemDTO> items; 

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getLinkText() {
        return linkText;
    }

    public void setLinkText(String linkText) {
        this.linkText = linkText;
    }
    
    

    public List<VtexItemDTO> getItems() {
        return items;
    }

    public void setItems(List<VtexItemDTO> items) {
        this.items = items;
    }

}
