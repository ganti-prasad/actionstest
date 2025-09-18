package com.example.demo.controllers;

import com.example.demo.exceptions.BookIdMismatchException;
import com.example.demo.exceptions.BookNotFoundException;
import com.example.demo.persistence.model.Book;
import com.example.demo.persistence.repo.BookRepository;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;


/**
 * ! Simple Book Controller with basic CRUD Operations exposing
 * ! Books resources with some simple validation
 */
@RestController
@RequestMapping("/apiv1/books")
public class BookController {

    @Autowired
    private BookRepository bookRepository;

    @GetMapping
    public Iterable<Book> findAll() {
        return bookRepository.findAll();
    }

    @GetMapping("/title/{bookTitle}")
    public List<Book> findByTitle(@PathVariable String bookTitle) {
        return bookRepository.findByTitle(bookTitle);
    }

    @GetMapping("/{id}")
    public Book findById(@PathVariable Long id) {
        return bookRepository.findById(id).orElseThrow(BookNotFoundException::new);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book create(@RequestBody Book book) {
        return bookRepository.save(book);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id){
        bookRepository.findById(id).orElseThrow(BookNotFoundException::new);
        bookRepository.deleteById(id);
    }

    @PutMapping("/{id}")
    public Book update(@RequestBody Book book, @PathVariable Long id) {
        if(book.getId() != id){
            throw new BookIdMismatchException();
        }
        bookRepository.findById(id).orElseThrow(BookNotFoundException::new);
        return bookRepository.save(book);
    }

    @GetMapping("/gettnx")
    public ModelAndView getTnx() throws IOException {
    	String key ="ePLAse";
    	String salt = "BkOjbvlxLxH8fEyttBC7msPS4B1pbxit";
    	String txnid = "WISD-LCZEVCWGCGLDJ6";
    	String command ="verify_payment";
        String hash = this.generateSHA512Hash(key,txnid,command,salt);
        
    	FormBody formBody = new FormBody.Builder().
    			add("var1",txnid).
    			add("key",key).
    			add("command",command).
    			add("hash","hash")
    			.build();
    	
     	Request request = new Request.Builder()
     	        .url("https://test.payu.in/merchant/postservice")
     	        .post(formBody)
     	        .build();
     	System.out.println("request = " + request.body().toString());
     	
    	OkHttpClient client = new OkHttpClient().newBuilder()
    			  .build();
    	
    			//MediaType mediaType = MediaType.parse("application/x-www-form-urlencoded;charset=UTF-8");
    			//okhttp3.RequestBody body = okhttp3.RequestBody.create(mediaType, request);
    			
    	     	Response response = client.newCall(request).execute();

    			/*Request request = new Request.Builder()
    			  .url("https://test.payu.in/_payment")
    			  .method("POST", body)
    			  .addHeader("Cookie", "JSESSIONID=87496BC7E53AEBEF18B2BC844DABDD32")
    			  .build();*/
    			//Response response = client.newCall(request).execute();
    			System.out.println("...........\n" + response.message());
    			System.out.println("BODY: \n" + response.body().string());
    			System.out.println("BODY: \n" + response.request().url().toString());
    			String redirectUrl = response.request().url().toString();

    			
    	redirectUrl = null;;
		return new ModelAndView("redirect:"+redirectUrl );

    }
    @GetMapping("/geturl")
    public ModelAndView getURL() throws IOException {
    	LocalDateTime localDateTime = LocalDateTime.now();

    	String txnid = "WISD-"+generateAlphaNumericString(14);
    	System.out.println("TNX ID : " + txnid );
    	String key ="ePLAse";
    	String amount = "9999.99";
    	String firstname = "";
    	String lastname = "";
    	String productinfo = "Inspection";
    	String email = "";
    	String URL = "https://test.payu.in/_payment" ;
    	String surl = "https://216.48.190.203:8443/apiv2/payments/success";
    	String furl = "https://216.48.190.203:8443/apiv2/payments/failure";
    	String phone = "9243025736";
    	String salt = "BkOjbvlxLxH8fEyttBC7msPS4B1pbxit";
        String udf1 = "2";
        String udf2 = "";
        String hash = this.generateSHA512Hash(key,txnid,amount,productinfo,firstname,email,udf1,udf2,"","","","","","","","",salt);
        System.out.println("HASH : " + hash);
        
    	FormBody formBody = new FormBody.Builder().
    			add("txnid",txnid).
    			add("key",key).
    			add("enforce_paymethod","creditcard|debitcard|netbanking|upi").
    			add("productinfo",productinfo).
    			add("amount",amount).
    			add("email", email).
    			add("firstname",firstname).
    			add("lastname",lastname).
    			add("surl", surl).
    			add("furl", furl).
    			add("phone", phone).
    			add("udf1", udf1).
    			add("hash", hash)
    			.build();
    	
    	//String postBody = "{\"key\":\"gtKFFx\",\"txnid\":\"WD6svtqtjRdl4d1\",\"productinfo\":\"Inspection\",\"amount\":\"1\",\"email\":\"prasad@gmail.com\",\"firstname\":\"prasad\",\"lastname\":\"g\",\"surl\":\"https\":\"//216.48.190.203\":\"8443/apiv2/payments/success\",\"furl\":\"https\":\"//216.48.190.203\":\"8443/apiv2/payments/success\",\"phone\":\"1121\",\"udf1\":\"2\",\"hash\":\"4d50adcbe0ce27dea7bfb558f209f03afe9659df83d5dd91dbd11988140093c049dede8f8b56a1250dbe49c969640969ea0847e9e6e06a58d764a6cccfb2b1d0\"}";
    	
     	Request request = new Request.Builder()
     	        .url("https://test.payu.in/_payment")
     	        .post(formBody)
     	        .build();
     	System.out.println("request = " + request.body().toString());
     	
    	OkHttpClient client = new OkHttpClient().newBuilder()
    			  .build();
    	
    			//MediaType mediaType = MediaType.parse("application/x-www-form-urlencoded;charset=UTF-8");
    			//okhttp3.RequestBody body = okhttp3.RequestBody.create(mediaType, request);
    			
    	     	Response response = client.newCall(request).execute();

    			/*Request request = new Request.Builder()
    			  .url("https://test.payu.in/_payment")
    			  .method("POST", body)
    			  .addHeader("Cookie", "JSESSIONID=87496BC7E53AEBEF18B2BC844DABDD32")
    			  .build();*/
    			//Response response = client.newCall(request).execute();
    			System.out.println("...........\n" + response.message());
    			System.out.println("BODY: \n" + response.body().string());
    			System.out.println("BODY: \n" + response.request().url().toString());
    			String redirectUrl = response.request().url().toString();
    			try {
    				response.close();
    			}catch(Exception e) {
    				e.printStackTrace();
    			}
    			//return response;
    	    	return new ModelAndView("redirect:"+redirectUrl);

    }

	public String generateSHA512Hash(String... fields) {
	    try {
	        // Concatenate the fields with '|'
	        StringBuilder concatenatedFields = new StringBuilder();
	        for (String field : fields) {
	            concatenatedFields.append(field).append("|");
	        }
	        // Remove the last '|'
	        concatenatedFields.setLength(concatenatedFields.length() - 1);
	        System.out.println(concatenatedFields);

	        // Get the bytes of the concatenated string
	        byte[] bytes = concatenatedFields.toString().getBytes(StandardCharsets.UTF_8);

	        // Create MessageDigest instance for SHA-512
	        MessageDigest md = MessageDigest.getInstance("SHA-512");

	        // Perform the hash computation
	        byte[] hashedBytes = md.digest(bytes);

	        // Convert the byte array into a hexadecimal string
	        StringBuilder hexString = new StringBuilder();
	        for (byte b : hashedBytes) {
	            String hex = Integer.toHexString(0xff & b);
	            if (hex.length() == 1) hexString.append('0');
	            hexString.append(hex);
	        }

	        return hexString.toString();
	    } catch (NoSuchAlgorithmException e) {
	        throw new RuntimeException(e);
	    }
    }
	
	public static String generateAlphaNumericString(int length) {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder(length);

        Random random = new Random();
        for (int i = 0; i < length; i++) {
            int index = random.nextInt(characters.length());
            sb.append(characters.charAt(index));
        }

        return sb.toString();
    }
}