package com.travelpro.supplier;

import com.travelpro.common.exception.ResourceNotFoundException;
import com.travelpro.supplier.dto.SupplierRequest;
import com.travelpro.supplier.dto.SupplierResponse;
import com.travelpro.tenant.TenantContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public SupplierService(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    @Transactional(readOnly = true)
    public Page<SupplierResponse> list(String search, Pageable pageable) {
        return supplierRepository.search(TenantContext.requireTenantId(), search, pageable)
                .map(SupplierResponse::from);
    }

    @Transactional(readOnly = true)
    public SupplierResponse get(Long id) {
        return SupplierResponse.from(loadOwned(id));
    }

    @Transactional
    public SupplierResponse create(SupplierRequest req) {
        Supplier s = new Supplier();
        apply(s, req);
        return SupplierResponse.from(supplierRepository.save(s));
    }

    @Transactional
    public SupplierResponse update(Long id, SupplierRequest req) {
        Supplier s = loadOwned(id);
        apply(s, req);
        return SupplierResponse.from(supplierRepository.save(s));
    }

    @Transactional
    public void delete(Long id) {
        Supplier s = loadOwned(id);
        s.setActive(false);
        supplierRepository.save(s);
    }

    private Supplier loadOwned(Long id) {
        return supplierRepository.findByIdAndTenantId(id, TenantContext.requireTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found: " + id));
    }

    private void apply(Supplier s, SupplierRequest req) {
        s.setName(req.name());
        s.setEmail(req.email());
        s.setPhone(req.phone());
        s.setType(req.type() != null ? req.type() : Supplier.SupplierType.OTHER);
        s.setAddress(req.address());
        s.setNotes(req.notes());
    }
}
