package com.smart.healthcare.service;

import com.smart.healthcare.dto.AuthDTO;
import com.smart.healthcare.dto.DoctorRegisterDTO;
import com.smart.healthcare.dto.ProfileDTO;
import com.smart.healthcare.entity.*;
import com.smart.healthcare.repository.DoctorRepository;
import com.smart.healthcare.repository.SpecialtyRepository;
import com.smart.healthcare.repository.UserProfileRepository;
import com.smart.healthcare.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.net.PasswordAuthentication;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;
    private final DoctorRepository doctorRepository;
    private final SpecialtyRepository specialtyRepository;
    @Transactional
    public void register(AuthDTO.RegisterRequest request){
        if (userRepository.existsByUsername(request.getUsername())){
            throw new IllegalArgumentException("Tên tài khoản này đã được sử dụng!");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        user.setRole(Role.PATIENT);

        UserProfile profile = new UserProfile();
        profile.setUser(user);
        profile.setFullName(request.getFullName());
        profile.setPhoneNumber(request.getPhoneNumber());
        profile.setEmail(request.getEmail());
        profile.setDateOfBirth(request.getDateOfBirth());
        profile.setGender(request.getGender());

        user.setProfile(profile);
        userRepository.save(user);
    }
    @Transactional(readOnly = true)
    public ProfileDTO.Response getProfile(String username){
        User user = userRepository.findByUsername(username)
                .orElseThrow(()-> new RuntimeException("Người dùng không tồn tại"));
        UserProfile profile = user.getProfile();
        String roleName = (user.getRole() != null) ? user.getRole().name() : "UNKNOWN";

        String fullName = (profile != null) ? profile.getFullName() : "Thành viên hệ thống";
        String phoneNumber = (profile != null) ? profile.getPhoneNumber() : "";
        String email = (profile != null) ? profile.getEmail() : "";
        java.time.LocalDate dob = (profile != null) ? profile.getDateOfBirth() : null;
        String gender = (profile != null) ? profile.getGender() : "";

        return new ProfileDTO.Response(
                user.getId(),
                user.getUsername(),
                roleName,
                fullName,
                phoneNumber,
                email,
                dob,
                gender
        );
    }
    @Transactional
    public void updateProfile(String username, ProfileDTO.UpdateRequest request){
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Người dùng không tồn tại"));
        UserProfile profile = user.getProfile();

        profile.setFullName(request.getFullName());
        profile.setPhoneNumber(request.getPhoneNumber());
        profile.setEmail(request.getEmail());
        profile.setDateOfBirth(request.getDateOfBirth());
        profile.setGender(request.getGender());

        profileRepository.save(profile);
    }
    @Transactional(rollbackFor = Exception.class)
    public void createDoctorAccount(DoctorRegisterDTO dto) throws Exception {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new Exception("Tên tài khoản '" + dto.getUsername() + "' đã tồn tại trên hệ thống!");
        }

        Specialty specialty = specialtyRepository.findById(dto.getSpecialtyId())
                .orElseThrow(() -> new Exception("Chuyên khoa được chọn không tồn tại!"));

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword())); // Mã hóa băm mật khẩu
        user.setRole(Role.DOCTOR); // Định danh quyền DOCTOR theo Enum của bạn

        UserProfile profile = new UserProfile();
        profile.setUser(user);
        profile.setFullName(dto.getFullName());
        profile.setPhoneNumber(dto.getPhoneNumber());
        profile.setEmail(dto.getEmail());
        user.setProfile(profile);

        userRepository.save(user);

        Doctor doctor = new Doctor();
        doctor.setUser(user);
        doctor.setSpecialty(specialty);
        doctor.setDegree(dto.getDegree());

        doctorRepository.save(doctor);
    }
}
