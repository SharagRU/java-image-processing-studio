package edu.studio;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.Map;
import javax.imageio.ImageIO;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class ImageController {
    private final ObjectMapper mapper = new ObjectMapper();

    @PostMapping(value="/process", consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<byte[]> process(
            @RequestParam("image") MultipartFile file,
            @RequestParam("operation") String operation,
            @RequestParam(defaultValue="0") int brightness,
            @RequestParam(defaultValue="horizontal") String flip,
            @RequestParam(defaultValue="0") int x,
            @RequestParam(defaultValue="0") int y,
            @RequestParam(defaultValue="100") int width,
            @RequestParam(defaultValue="100") int height,
            @RequestParam(required=false) String kernel) throws IOException {
        if (file.isEmpty()) return ResponseEntity.badRequest().build();
        BufferedImage input=ImageIO.read(file.getInputStream());
        if(input==null) return ResponseEntity.badRequest().build();
        float[] values=null;
        if(kernel!=null && !kernel.isBlank()){
            double[] nums=mapper.readValue(kernel,double[].class);
            if(nums.length!=9) return ResponseEntity.badRequest().build();
            values=new float[9]; for(int i=0;i<9;i++) values[i]=(float)nums[i];
        }
        BufferedImage output=ImageProcessor.apply(input,operation,brightness,flip,x,y,width,height,values);
        ByteArrayOutputStream bytes=new ByteArrayOutputStream(); ImageIO.write(output,"png",bytes);
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG)
                .header(HttpHeaders.CONTENT_DISPOSITION,"inline; filename=processed.png").body(bytes.toByteArray());
    }

    @GetMapping("/health")
    public Map<String,String> health(){ return Map.of("status","ok","service","Java Image Processing Studio"); }
}
