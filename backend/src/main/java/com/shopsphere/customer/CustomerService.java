
package com.shopsphere.customer;

import com.shopsphere.common.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer createCustomer(Customer customer) {
        customer.setId(null);

        String email = customer.getEmail().trim().toLowerCase();

        if (customerRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException(
                "Customer with this email already exists"
            );
        }

        customer.setEmail(email);
        return customerRepository.save(customer);
    }

    @Transactional(readOnly = true)
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Customer> getActiveCustomers() {
        return customerRepository.findByActiveTrue();
    }

    @Transactional(readOnly = true)
    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Customer not found with ID: " + id
                )
            );
    }

    @Transactional(readOnly = true)
    public Customer getCustomerByEmail(String email) {
        return customerRepository.findByEmailIgnoreCase(email.trim())
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Customer not found with email: " + email
                )
            );
    }

    @Transactional(readOnly = true)
    public List<Customer> searchCustomers(String keyword) {
        return customerRepository
            .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                keyword, keyword
            );
    }

    public Customer updateCustomer(Long id, Customer updatedCustomer) {
        Customer existing = getCustomerById(id);

        String email = updatedCustomer.getEmail().trim().toLowerCase();

        if (!existing.getEmail().equalsIgnoreCase(email)
                && customerRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException(
                "Another customer already uses this email"
            );
        }

        existing.setFirstName(updatedCustomer.getFirstName());
        existing.setLastName(updatedCustomer.getLastName());
        existing.setEmail(email);
        existing.setPhone(updatedCustomer.getPhone());
        existing.setAddress(updatedCustomer.getAddress());
        existing.setCity(updatedCustomer.getCity());
        existing.setState(updatedCustomer.getState());
        existing.setCountry(updatedCustomer.getCountry());
        existing.setPostalCode(updatedCustomer.getPostalCode());
        existing.setActive(updatedCustomer.getActive());

        return customerRepository.save(existing);
    }

    public void deleteCustomer(Long id) {
        Customer customer = getCustomerById(id);
        customerRepository.delete(customer);
    }
}
