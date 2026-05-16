package com.book.controller;

import com.book.common.R;
import com.book.dto.CoverDTO;
import com.book.entity.CoverImage;
import com.book.service.CoverImageService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api")
public class CoverController {

    @Resource
    private CoverImageService coverImageService;

    @PostMapping("/cover/upload")
    public R<CoverDTO> upload(@RequestParam("file") MultipartFile file,
                              @RequestParam(value = "bookId", required = false) Long bookId,
                              @RequestHeader("X-Token") String token) {
        try {
            int dailyLimit = coverImageService.getDailyLimit();
            CoverDTO dto = coverImageService.upload(file, bookId, token, dailyLimit);
            return R.ok(dto);
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        } catch (Exception e) {
            return R.fail("上传失败: " + e.getMessage());
        }
    }

    @GetMapping("/cover/{id}")
    public byte[] getImage(@PathVariable String id) {
        byte[] data = coverImageService.getImageData(id);
        if (data == null) return new byte[0];
        return data;
    }

    @GetMapping("/cover/book/{bookId}")
    public R<String> getBookCover(@PathVariable Long bookId) {
        CoverImage img = coverImageService.getApprovedCover(bookId);
        return R.ok(img != null ? img.getId() : null);
    }

    @GetMapping("/cover/pending")
    public R<?> pendingList(@RequestHeader("X-Token") String token) {
        return R.ok(coverImageService.listPending());
    }

    @PostMapping("/cover/audit/{id}")
    public R<Void> audit(@PathVariable String id,
                         @RequestParam Integer status,
                         @RequestHeader("X-Token") String token) {
        coverImageService.audit(id, status);
        return R.ok();
    }
}
