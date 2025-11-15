package com.clouddrive.app.serivce;

import com.clouddrive.app.model.UploadedFile;
import com.clouddrive.app.model.User;
import com.clouddrive.app.repository.FileRepository;
import com.clouddrive.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class FileService {

    @Autowired
    private FileRepository fileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private S3Client s3Client;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    public List<UploadedFile> uploadedFilesListByUser(Long userId){
        return fileRepository.findByUser_IdOrderByUploadedAtDesc(userId);
    }

    public String uploadFile(MultipartFile file)throws IOException {
        String newFileName = file.getOriginalFilename() + "-" + Instant.now().toEpochMilli();
        try{

            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName).key(newFileName).contentType(file.getContentType())
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromBytes(file.getBytes()));

        }catch (IOException e){
            throw new IOException("Error while uploading file"+e.getMessage());
        }

        return newFileName;
    }

    public byte[] downloadFile(String fileKey) throws FileNotFoundException {
        try{
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucketName).key(fileKey)
                    .build();
            return s3Client.getObjectAsBytes(getObjectRequest).asByteArray();
        }catch (S3Exception e){
            throw new FileNotFoundException("Selected file not available for download.");
        }
    }

    public void deleteFile(String fileKey) throws IOException {
        try{
            DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest
                    .builder().bucket(bucketName)
                    .key(fileKey).build();

            s3Client.deleteObject(deleteObjectRequest);
        }catch (S3Exception e){
            throw new IOException("Unable to delete the file.");
        }
    }







}
