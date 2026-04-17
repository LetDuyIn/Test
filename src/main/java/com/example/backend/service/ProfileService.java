package com.example.backend.service;

// 1. Framework & Thư viện hỗ trợ
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

// 2. DTOs
import com.example.backend.dto.response.ProfileResponse;
// Nếu có UpdateProfileRequest thì import thêm ở đây

// 3. Entities
import com.example.backend.entity.User;
import com.example.backend.entity.ClubMember;
import com.example.backend.entity.PointLedger;
import com.example.backend.entity.PointSourceType;

// 4. Repositories
import com.example.backend.repository.UserRepository;
import com.example.backend.repository.ClubMemberRepository;
import com.example.backend.repository.PointLedgerRepository;

@Service
@RequiredArgsConstructor
public class ProfileService {
    private final UserRepository userRepository;
    private final ClubMemberRepository clubMemberRepository;
    private final PointLedgerRepository pointLedgerRepository;

    public ProfileResponse getProfileByUserName(String userName) {
        User user = userRepository.findByEmailStudent(userName)
                .orElseGet(() -> userRepository.findByStudentCode(userName)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng!")));

        ClubMember memberInfo = clubMemberRepository.findByUserId(user.getId())
                .orElse(null);
        
        Double trainingPts = pointLedgerRepository.sumPointsByUserIdAndType(user.getId(), PointSourceType.training);
        Double contestPts = pointLedgerRepository.sumPointsByUserIdAndType(user.getId(), PointSourceType.contest);
        
        trainingPts = (trainingPts != null) ? trainingPts : 0.0;
        contestPts = (contestPts != null) ? contestPts : 0.0;

        List<String> history = pointLedgerRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .limit(5)
                .map(ledger -> ledger.getReason() + " (+" + ledger.getPoints() + ")")
                .toList();

        return ProfileResponse.builder()
                .fullName(user.getFullName())
                .studentCode(user.getStudentCode())
                .faculty(user.getFaculty())
                .className(user.getClassName())
                .avatarUrl(user.getAvatarUrl())
                .role(memberInfo != null ? memberInfo.getRole().name() : "Guest")
                .trainingPoints(trainingPts)
                .contestPoints(contestPts)
                .totalPoints(trainingPts + contestPts) 
                .recentActivities(history)
                .build();
    }
}
