package com.prata925.domain.port.out;

import com.prata925.domain.model.SupplierProduct;
import java.util.List;

public interface SilverbeneCatalogPort {
    List<SupplierProduct> fetchCatalog();
}
