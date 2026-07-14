package com.travelpro.customer;

import com.travelpro.common.exception.ResourceNotFoundException;
import com.travelpro.customer.dto.CustomerRequest;
import com.travelpro.customer.dto.CustomerResponse;
import com.travelpro.tenant.TenantContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public Page<CustomerResponse> list(String search, Pageable pageable) {
        return customerRepository.search(TenantContext.requireTenantId(), search, pageable)
                .map(CustomerResponse::from);
    }

    @Transactional(readOnly = true)
    public CustomerResponse get(Long id) {
        return CustomerResponse.from(loadOwned(id));
    }

    @Transactional
    public CustomerResponse create(CustomerRequest req) {
        Customer c = new Customer();
        apply(c, req);
        // tenantId is stamped automatically on persist from TenantContext.
        return CustomerResponse.from(customerRepository.save(c));
    }

    @Transactional
    public CustomerResponse update(Long id, CustomerRequest req) {
        Customer c = loadOwned(id);
        apply(c, req);
        return CustomerResponse.from(customerRepository.save(c));
    }

    @Transactional
    public void delete(Long id) {
        Customer c = loadOwned(id);
        // Soft delete keeps historical bookings/ledgers intact.
        c.setActive(false);
        customerRepository.save(c);
    }

    private Customer loadOwned(Long id) {
        return customerRepository.findByIdAndTenantId(id, TenantContext.requireTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));
    }

    private void apply(Customer c, CustomerRequest req) {
        c.setName(req.name());
        c.setEmail(req.email());
        c.setPhone(req.phone());
        c.setType(req.type() != null ? req.type() : Customer.CustomerType.INDIVIDUAL);
        c.setDocumentNumber(req.documentNumber());
        c.setAddress(req.address());
        c.setNotes(req.notes());
    }
}
