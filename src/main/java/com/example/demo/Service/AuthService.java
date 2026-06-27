package com.example.demo.Service;


import com.example.demo.Repository.CustomerRepository;
import com.example.demo.Repository.UserRepository;
import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.model.Customer;
import com.example.demo.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.Optional;


@Service
public class AuthService {


    @Autowired
    private UserRepository userRepository;


    @Autowired
    private CustomerRepository customerRepository;


    public LoginResponse login(LoginRequest request) {


        String email = request.getEmail().trim();
        String password = request.getPassword().trim();


        // ================= USER (ADMIN / EMPLEADO)
        Optional<User> userOpt = userRepository.findByEmail(email);


        if (userOpt.isPresent()) {
            User user = userOpt.get();


            if (!Boolean.TRUE.equals(user.getIsActive())) {
                return new LoginResponse(false, "Usuario inactivo", null, null);
            }


            String dbPassword = user.getPassword() != null ? user.getPassword().trim() : "";


            if (dbPassword.equals(password)) {
                return new LoginResponse(
                        true,
                        "Login correcto",
                        user.getRole().getName(),
                        user.getFirstName()
                );
            }


            return new LoginResponse(false, "Password incorrecto", null, null);
        }


        // ================= CUSTOMER
        Optional<Customer> customerOpt = customerRepository.findByEmail(email);


        if (customerOpt.isPresent()) {
            Customer c = customerOpt.get();


            if (!Boolean.TRUE.equals(c.getIsActive())) {
                return new LoginResponse(false, "Cliente inactivo", null, null);
            }


            String dbPassword = c.getPassword() != null ? c.getPassword().trim() : "";


            if (dbPassword.equals(password)) {
                return new LoginResponse(
                        true,
                        "Login correcto",
                        "CUSTOMER",
                        c.getFirstName()
                );
            }


            return new LoginResponse(false, "Password incorrecto", null, null);
        }


        return new LoginResponse(false, "Usuario no encontrado", null, null);
    }
}
