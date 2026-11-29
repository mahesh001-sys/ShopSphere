
package com.shopsphere.customer;

import com.shopsphere.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId(1L);
        customer.setFirstName("Mahesh");
        customer.setLastName("Kumar");
        customer.setEmail("mahesh@example.com");
        customer.setPhone("9876543210");
        customer.setAddress("Madhapur");
        customer.setCity("Hyderabad");
        customer.setState("Telangana");
        customer.setCountry("India");
        customer.setPostalCode("500081");
        customer.setActive(true);
    }

    @Test
    void createCustomerShouldNormalizeEmailAndSave() {
        customer.setEmail("  MAHESH@EXAMPLE.COM  ");

        when(customerRepository.existsByEmailIgnoreCase("mahesh@example.com"))
                .thenReturn(false);
        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Customer result = customerService.createCustomer(customer);

        assertNull(result.getId());
        assertEquals("mahesh@example.com", result.getEmail());
        verify(customerRepository).existsByEmailIgnoreCase("mahesh@example.com");
        verify(customerRepository).save(customer);
    }

    @Test
    void createCustomerShouldRejectDuplicateEmail() {
        when(customerRepository.existsByEmailIgnoreCase("mahesh@example.com"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> customerService.createCustomer(customer));

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void getAllCustomersShouldReturnAllCustomers() {
        when(customerRepository.findAll()).thenReturn(List.of(customer));

        List<Customer> result = customerService.getAllCustomers();

        assertEquals(1, result.size());
        assertEquals("Mahesh", result.get(0).getFirstName());
    }

    @Test
    void getActiveCustomersShouldReturnActiveCustomers() {
        when(customerRepository.findByActiveTrue())
                .thenReturn(List.of(customer));

        List<Customer> result = customerService.getActiveCustomers();

        assertEquals(1, result.size());
        assertTrue(result.get(0).getActive());
        verify(customerRepository).findByActiveTrue();
    }

    @Test
    void getCustomerByIdShouldReturnCustomer() {
        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        Customer result = customerService.getCustomerById(1L);

        assertEquals(1L, result.getId());
        assertEquals("Mahesh", result.getFirstName());
    }

    @Test
    void getCustomerByIdShouldThrowWhenNotFound() {
        when(customerRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> customerService.getCustomerById(99L));
    }

    @Test
    void getCustomerByEmailShouldTrimEmail() {
        when(customerRepository.findByEmailIgnoreCase("mahesh@example.com"))
                .thenReturn(Optional.of(customer));

        Customer result = customerService.getCustomerByEmail("  mahesh@example.com  ");

        assertEquals("mahesh@example.com", result.getEmail());
        verify(customerRepository).findByEmailIgnoreCase("mahesh@example.com");
    }

    @Test
    void getCustomerByEmailShouldThrowWhenNotFound() {
        when(customerRepository.findByEmailIgnoreCase("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> customerService.getCustomerByEmail("unknown@example.com"));
    }

    @Test
    void searchCustomersShouldSearchFirstAndLastName() {
        when(customerRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                        "mah", "mah"))
                .thenReturn(List.of(customer));

        List<Customer> result = customerService.searchCustomers("mah");

        assertEquals(1, result.size());
        assertEquals("Mahesh", result.get(0).getFirstName());
        verify(customerRepository)
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                        "mah", "mah");
    }

    @Test
    void updateCustomerShouldUpdateCustomerAndNormalizeEmail() {
        Customer updatedCustomer = new Customer();
        updatedCustomer.setFirstName("Mahesh Updated");
        updatedCustomer.setLastName("Kumar");
        updatedCustomer.setEmail("  NEW@EXAMPLE.COM ");
        updatedCustomer.setPhone("9999999999");
        updatedCustomer.setAddress("Gachibowli");
        updatedCustomer.setCity("Hyderabad");
        updatedCustomer.setState("Telangana");
        updatedCustomer.setCountry("India");
        updatedCustomer.setPostalCode("500032");
        updatedCustomer.setActive(false);

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));
        when(customerRepository.existsByEmailIgnoreCase("new@example.com"))
                .thenReturn(false);
        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Customer result = customerService.updateCustomer(1L, updatedCustomer);

        assertEquals("Mahesh Updated", result.getFirstName());
        assertEquals("new@example.com", result.getEmail());
        assertEquals("9999999999", result.getPhone());
        assertEquals("Gachibowli", result.getAddress());
        assertEquals("500032", result.getPostalCode());
        assertFalse(result.getActive());

        verify(customerRepository).save(customer);
    }

    @Test
    void updateCustomerShouldRejectEmailUsedByAnotherCustomer() {
        Customer updatedCustomer = new Customer();
        updatedCustomer.setFirstName("Mahesh");
        updatedCustomer.setLastName("Kumar");
        updatedCustomer.setEmail("other@example.com");

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));
        when(customerRepository.existsByEmailIgnoreCase("other@example.com"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> customerService.updateCustomer(1L, updatedCustomer));

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void updateCustomerShouldAllowSameEmailIgnoringCase() {
        Customer updatedCustomer = new Customer();
        updatedCustomer.setFirstName("Mahesh");
        updatedCustomer.setLastName("Kumar");
        updatedCustomer.setEmail("MAHESH@EXAMPLE.COM");
        updatedCustomer.setActive(true);

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));
        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Customer result = customerService.updateCustomer(1L, updatedCustomer);

        assertEquals("mahesh@example.com", result.getEmail());
        verify(customerRepository, never())
                .existsByEmailIgnoreCase(anyString());
        verify(customerRepository).save(customer);
    }

    @Test
    void deleteCustomerShouldDeleteExistingCustomer() {
        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        customerService.deleteCustomer(1L);

        verify(customerRepository).delete(customer);
    }
}
