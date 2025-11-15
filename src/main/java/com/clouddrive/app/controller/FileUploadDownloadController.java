package com.clouddrive.app.controller;


import com.clouddrive.app.model.UploadedFile;
import com.clouddrive.app.model.User;
import com.clouddrive.app.repository.FileRepository;
import com.clouddrive.app.serivce.FileService;
import com.clouddrive.app.serivce.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.services.s3.S3Client;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/files")
public class FileUploadDownloadController {

    @Autowired
    private FileService fileService;

    @Autowired
    private UserService userService;

    @Value("${aws.s3.bucket-name}")
    private String s3BucketName;

    @Autowired
    private FileRepository fileRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model){
        String userName = userService.getCurrentUserName();
        User currentUser = userService.findUserByUserName(userName);
        if(userName==null){
            return "redirect:/auth/login";
        }
        List<UploadedFile> uploadedFileList = fileService.uploadedFilesListByUser(currentUser.getId());
        System.out.println(uploadedFileList);
        model.addAttribute("uploadedFilesList", uploadedFileList);
        model.addAttribute("user", currentUser);
        return "dashboard";
    }

    @PostMapping("/upload")
    public String uploadFiles(@RequestParam("file")List<MultipartFile> files, Model model){
        String userName = userService.getCurrentUserName();
        User currentUser = userService.findUserByUserName(userName);
        try{
            if(files != null){
                for(MultipartFile file : files) {
                    String fileName = fileService.uploadFile(file);

                    UploadedFile uploadedFile = new UploadedFile();
                    uploadedFile.setFileName(file.getOriginalFilename());
                    uploadedFile.setFileType(file.getContentType());
                    uploadedFile.setFileSize(file.getSize());
                    uploadedFile.setUploadedAt(LocalDateTime.now());
                    uploadedFile.setS3Key(fileName);
                    uploadedFile.setS3Url(s3BucketName);
                    uploadedFile.setUser(currentUser);


                    fileRepository.save(uploadedFile);


                }
            }
            model.addAttribute("fileUpload", "file(s) uploaded successfully");
            return "redirect:/files/dashboard";
        } catch (IOException e) {
            model.addAttribute("uploadError", e.getCause());
            return "redirect:/files/dashboard";
        }
    }

    @GetMapping("/download/{fileId}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable Long fileId, Model model) throws Exception {
        try{
            Optional<UploadedFile> file = fileRepository.findById(fileId);
            if(file.isEmpty()){
                throw new FileNotFoundException("Requested file does not exist");
            }
            byte[] fileStream = fileService.downloadFile(file.get().getS3Key());
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(file.get().getFileType()));
            headers.setContentDispositionFormData("attachment", file.get().getFileName());
            headers.setContentLength(file.get().getFileSize());
            return new ResponseEntity<>(fileStream, headers, HttpStatus.OK);

        }catch (Exception e){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

    }

    @PostMapping("/delete/{fileId}")
    public String deleteFile(@PathVariable Long fileId, Model model)throws IOException{
        try{
            Optional<UploadedFile> file = fileRepository.findById(fileId);
            if(file.isEmpty()){
                model.addAttribute("deleteFileEmpty", "Selected file does not exist");
            }
            fileService.deleteFile(file.get().getS3Key());
            fileRepository.deleteById(fileId);
            model.addAttribute("fileDelete", "file deleted successfully");
            return "redirect:/files/dashboard";
        } catch (Exception e) {
            model.addAttribute("deleteFileError", e.getMessage());
            return "redirect:/files/dashboard";
        }
    }

    @GetMapping("/getAllFiles")
    public String getAllFiles(Model model){
        List<UploadedFile> files = fileRepository.findAll();
        model.addAttribute("files", files);
        return "all-files";
    }

}
