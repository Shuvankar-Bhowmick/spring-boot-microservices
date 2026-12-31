package com.ecommerce.user.services;

import com.ecommerce.user.dtos.AddressDto;
import com.ecommerce.user.dtos.UserRequestDto;
import com.ecommerce.user.dtos.UserResponseDto;
import com.ecommerce.user.models.Address;
import com.ecommerce.user.models.User;
import com.ecommerce.user.repository.UserRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private static @NonNull User getUpdatedUser(User incomingUser, User existingUser) {
        if (incomingUser.getFirstName() != null && !incomingUser.getFirstName().isBlank()) {
            existingUser.setFirstName(incomingUser.getFirstName());
        }
        if (incomingUser.getLastName() != null && !incomingUser.getLastName().isBlank()) {
            existingUser.setLastName(incomingUser.getLastName());
        }
        if (incomingUser.getEmail() != null && !incomingUser.getEmail().isBlank()) {
            existingUser.setEmail(incomingUser.getEmail());
        }
        return existingUser;
    }

    @Override
    public List<UserResponseDto> fetchAllUsers() {
        return userRepository.findAll().stream().map(this::mapToUserResponse).toList();
    }

    @Override
    public String addUser(UserRequestDto user) {
        userRepository.save(mapToUserFromUserRequest(user));
        return "User added successfully";
    }

    @Override
    public Optional<UserResponseDto> getUserById(String id) {
        return userRepository.findById(String.valueOf(id)).map(this::mapToUserResponse);
    }

    @Override
    public Optional<UserResponseDto> updateUserById(String id, UserRequestDto user) {
        if (id == null || user == null) {
            return Optional.empty();
        }

        return userRepository.findById(id)
                .map(existingUser -> getUpdatedUser(mapToUserFromUserRequest(user), existingUser))
                .map(userRepository::save)
                .map(this::mapToUserResponse);
    }

    private UserResponseDto mapToUserResponse(User user) {
        UserResponseDto userResponse = new UserResponseDto();
        userResponse.setId(user.getId());
        userResponse.setFirstName(user.getFirstName());
        userResponse.setLastName(user.getLastName());
        userResponse.setEmail(user.getEmail());
        userResponse.setPhone(user.getPhone());
        userResponse.setRole(user.getRole());
        if (user.getAddress() != null) {
            Address address = user.getAddress();
            AddressDto addressResponse = new AddressDto();
            addressResponse.setStreet(address.getStreet());
            addressResponse.setCity(address.getCity());
            addressResponse.setState(address.getState());
            addressResponse.setCountry(address.getCountry());
            addressResponse.setZipcode(address.getZipcode());
            userResponse.setAddress(addressResponse);
        }
        return userResponse;
    }

    private User mapToUserFromUserRequest(UserRequestDto userRequestDto) {
        User user = new User();
        user.setFirstName(userRequestDto.getFirstName());
        user.setLastName(userRequestDto.getLastName());
        user.setEmail(userRequestDto.getEmail());
        user.setPhone(userRequestDto.getPhone());
        if (userRequestDto.getAddress() != null) {
            AddressDto addressDto = userRequestDto.getAddress();
            Address address = new Address();
            address.setStreet(addressDto.getStreet());
            address.setCity(addressDto.getCity());
            address.setState(addressDto.getState());
            address.setCountry(addressDto.getCountry());
            address.setZipcode(addressDto.getZipcode());
            user.setAddress(address);
        }
        return user;
    }
}
