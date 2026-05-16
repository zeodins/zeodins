package com.book.service;

import com.book.dto.CoverDTO;
import com.book.entity.CoverImage;
import com.book.entity.SysUser;
import com.book.repository.CoverImageRepository;
import org.bson.types.Binary;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CoverImageService {

    @Resource
    private CoverImageRepository coverImageRepository;

    @Resource
    private UserService userService;

    public CoverDTO upload(MultipartFile file, Long bookId, String token, int dailyLimit) throws IOException {
        SysUser user = userService.getUserByToken(token);
        if (user == null) throw new RuntimeException("未登录");

        // 检查每日上传限制
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = todayStart.plusDays(1);
        long todayCount = coverImageRepository.countByUploadUserIdAndUploadTimeBetween(
                user.getId(), todayStart, todayEnd);
        if (todayCount >= dailyLimit) throw new RuntimeException("今日上传次数已达上限(" + dailyLimit + "次)");

        CoverImage img = new CoverImage();
        img.setFileName(file.getOriginalFilename());
        img.setFileSize(file.getSize());
        img.setContentType(file.getContentType());
        img.setData(file.getBytes());
        img.setBookId(bookId);
        img.setAuditStatus(0);
        img.setUploadUserId(user.getId());
        img.setUploadTime(LocalDateTime.now());

        CoverImage saved = coverImageRepository.save(img);

        CoverDTO dto = new CoverDTO();
        dto.setId(saved.getId());
        dto.setFileName(saved.getFileName());
        dto.setFileSize(saved.getFileSize());
        dto.setBookId(saved.getBookId());
        dto.setAuditStatus(saved.getAuditStatus());
        dto.setUploadTime(saved.getUploadTime());
        return dto;
    }

    public byte[] getImageData(String id) {
        return coverImageRepository.findById(id)
                .map(CoverImage::getData)
                .orElse(null);
    }

    public CoverImage getById(String id) {
        return coverImageRepository.findById(id).orElse(null);
    }

    public CoverImage getApprovedCover(Long bookId) {
        return coverImageRepository.findByBookIdAndAuditStatus(bookId, 1);
    }

    public List<CoverDTO> listPending() {
        return coverImageRepository.findByAuditStatusOrderByUploadTimeDesc(0).stream().map(img -> {
            CoverDTO dto = new CoverDTO();
            dto.setId(img.getId());
            dto.setFileName(img.getFileName());
            dto.setFileSize(img.getFileSize());
            dto.setBookId(img.getBookId());
            dto.setAuditStatus(img.getAuditStatus());
            dto.setUploadTime(img.getUploadTime());
            return dto;
        }).collect(Collectors.toList());
    }

    public void audit(String id, Integer status) {
        CoverImage img = coverImageRepository.findById(id).orElse(null);
        if (img != null) {
            img.setAuditStatus(status);
            coverImageRepository.save(img);
        }
    }

    public int getDailyLimit() {
        return 5; // 默认值，会被 Apollo 覆盖
    }
}
