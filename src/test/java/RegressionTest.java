import java.nio.file.*;
import java.io.*;
import java.util.*;
import java.util.zip.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
public final class RegressionTest {
    static void check(boolean b,String message){if(!b)throw new AssertionError(message);}
    static String extension(Path p){String n=p.getFileName().toString();return n.substring(n.lastIndexOf('.')+1);}
    public static void main(String[] args)throws Exception{
        FileCarving.main(new String[]{"--self-test"});
        Path d=Files.createTempDirectory("regression-");try{
            BufferedImage image=new BufferedImage(16,16,BufferedImage.TYPE_INT_RGB);image.setRGB(4,5,0xff3288cc);
            Path png=d.resolve("photo.png"),jpg=d.resolve("photo.jpg"),zip=d.resolve("archive.zip");ImageIO.write(image,"png",png.toFile());ImageIO.write(image,"jpg",jpg.toFile());try(ZipOutputStream z=new ZipOutputStream(Files.newOutputStream(zip))){z.putNextEntry(new ZipEntry("sample.txt"));z.write("test fixture".getBytes());z.closeEntry();}
            ByteArrayOutputStream disk=new ByteArrayOutputStream();disk.write(new byte[65533]);for(Path f:List.of(png,jpg,zip)){disk.write(Files.readAllBytes(f));disk.write(new byte[13]);}Path raw=d.resolve("disk.raw");byte[] original=disk.toByteArray();Files.write(raw,original);Path output=d.resolve("recovered");check(FileCarving.recover(raw,output)==3,"three real formats");check(Arrays.equals(original,Files.readAllBytes(raw)),"source unchanged");try(var ls=Files.list(output)){List<Path> files=ls.toList();for(Path f:List.of(png,jpg,zip)){String ext=extension(f);Path recovered=files.stream().filter(x->extension(x).equals(ext)).findFirst().orElseThrow();check(Arrays.equals(Files.readAllBytes(f),Files.readAllBytes(recovered)),"recovery byte equality "+ext);}}
            System.out.println("FileCarving: regression passed");
        }finally{try(var paths=Files.walk(d)){for(Path p:paths.sorted(Comparator.reverseOrder()).toList())Files.deleteIfExists(p);}}
    }
}
