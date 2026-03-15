package com.ray.consentra.utils;

import android.content.Context;
import android.os.Environment;

import java.io.File;
import java.io.FileOutputStream;

public class PdfGenerator {

    public static String generateAgreementPdf(Context context,
                                              String email,
                                              String content,
                                              String status,
                                              String hash){

        try{

            File dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);

            File file = new File(dir,
                    "agreement_"+System.currentTimeMillis()+".txt");

            FileOutputStream fos = new FileOutputStream(file);

            String text =
                    "CONSENTRA AGREEMENT\n\n" +
                            "Recipient: " + email + "\n\n" +
                            "Status: " + status + "\n\n" +
                            "Agreement Content:\n" +
                            content + "\n\n" +
                            "Security Hash:\n" +
                            hash;

            fos.write(text.getBytes());
            fos.close();

            return file.getAbsolutePath();

        }catch(Exception e){
            e.printStackTrace();
            return null;
        }

    }
}