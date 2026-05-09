package com.kd.service;

import com.kd.entity.CustomerProfile;
import com.kd.entity.UserAccount;
import com.kd.repository.CustomerProfileRepository;
import com.kd.repository.UserAccountRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserAccountRepository userAccountRepository;
    private final CustomerProfileRepository customerProfileRepository;

    public UserService(
            UserAccountRepository userAccountRepository,
            CustomerProfileRepository customerProfileRepository
    ) {
        this.userAccountRepository = userAccountRepository;
        this.customerProfileRepository = customerProfileRepository;
    }

    public boolean existsByEmail(String email) {
        return userAccountRepository.existsByEmail(email);
    }

    public boolean existsByPhoneNumber(String phoneNumber) {
        return phoneNumber != null && customerProfileRepository.existsByPhoneNumber(phoneNumber);
    }

    public Long createUser(String email, String passwordHash) {
        UserAccount userAccount = new UserAccount();
        userAccount.setEmail(email);
        userAccount.setPasswordHash(passwordHash);
        userAccount.setStatus("PENDING_VERIFICATION");
        return userAccountRepository.save(userAccount).getId();
    }

    public UserProfileRecord createCustomerProfile(
            Long userId,
            String fullName,
            String phoneNumber,
            String dateOfBirth,
            String gender,
            String address,
            String occupation,
            String customerType
    ) {
        UserAccount userAccount = userAccountRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User profile not found for userId: " + userId));

        Optional<CustomerProfile> existingProfile = customerProfileRepository.findByUserAccountId(userId);
        CustomerProfile customerProfile = existingProfile.orElseGet(CustomerProfile::new);
        customerProfile.setUserAccount(userAccount);
        customerProfile.setFullName(fullName);
        customerProfile.setPhoneNumber(phoneNumber);
        customerProfile.setDateOfBirth(dateOfBirth);
        customerProfile.setGender(gender);
        customerProfile.setAddress(address);
        customerProfile.setOccupation(occupation);
        customerProfile.setCustomerType(customerType);

        CustomerProfile savedProfile = customerProfileRepository.save(customerProfile);

        return toRecord(userAccount, savedProfile);
    }

    public UserProfileRecord getUserProfile(Long userId) {
        UserAccount userAccount = userAccountRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User profile not found for userId: " + userId));

        CustomerProfile customerProfile = customerProfileRepository.findByUserAccountId(userId)
                .orElse(null);

        return toRecord(userAccount, customerProfile);
    }

    public void assignDefaultRole(Long userId) {
        System.out.println("Default role assigned to userId: " + userId);
    }

    private UserProfileRecord toRecord(UserAccount userAccount, CustomerProfile customerProfile) {
        if (userAccount == null) {
            throw new IllegalArgumentException("User account is required");
        }

        return UserProfileRecord.builder()
                .userId(userAccount.getId())
                .email(userAccount.getEmail())
                .passwordHash(userAccount.getPasswordHash())
                .fullName(customerProfile != null ? customerProfile.getFullName() : null)
                .phoneNumber(customerProfile != null ? customerProfile.getPhoneNumber() : null)
                .dateOfBirth(customerProfile != null ? customerProfile.getDateOfBirth() : null)
                .gender(customerProfile != null ? customerProfile.getGender() : null)
                .address(customerProfile != null ? customerProfile.getAddress() : null)
                .occupation(customerProfile != null ? customerProfile.getOccupation() : null)
                .customerType(customerProfile != null ? customerProfile.getCustomerType() : null)
                .status(userAccount.getStatus())
                .build();
    }
}
