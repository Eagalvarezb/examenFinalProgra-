/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.umg.examenfinal.service;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.umg.examenfinal.model.Pago;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.classic.methods.HttpDelete;
import org.apache.hc.client5.http.classic.methods.HttpPut;
import org.apache.hc.client5.http.entity.EntityBuilder;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.ContentType;

import java.io.InputStream;
import java.util.List;
/**
 *
 * @author eagab
 */
public class service {
    private static final String BASE_URL = "https://apirestfinal-antigua.onrender.com/api/pagos/carnet/A2025002";//url del api
    private static final ObjectMapper mapper = new ObjectMapper();

    // GET clientes
    public List<Pago> getAll() throws Exception {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpGet request = new HttpGet(BASE_URL);
            ClassicHttpResponse response = (ClassicHttpResponse) client.execute(request);
            InputStream is = response.getEntity().getContent();
            return mapper.readValue(is, new TypeReference<List<Pago>>() {});
        }
    }
    public Pago getOne(String carnet) throws Exception {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpGet request = new HttpGet(BASE_URL + "/api/pagos/carnet/" + carnet);
            ClassicHttpResponse response = (ClassicHttpResponse) client.execute(request);
            InputStream is = response.getEntity().getContent();
            JsonNode node = mapper.readTree(is);
            if (node.has("data") && !node.get("data").isNull()) {
                return mapper.treeToValue(node.get("data"), Pago.class);
            } else {
                return null;
            }
        }
    }

    // POST crear cliente
    public Pago createPago( Pago p) throws Exception {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpPost request = new HttpPost(BASE_URL + "/api/pagos");
            
            if(p.getFecha_pago()== null || p.getFecha_pago().isEmpty()){
                String now = java.time.Instant.now().toString();
                p.setFecha_pago(now);
            }
            if(p.getEstatus()== null || p.getEstatus().isEmpty()){
                String Pendiente="Pendiente";
                p.setEstatus(Pendiente);
            }
            String json = mapper.writeValueAsString(p);

            request.setEntity(EntityBuilder.create()
                    .setText(json)
                    .setContentType(ContentType.APPLICATION_JSON)
                    .build());

            ClassicHttpResponse response = (ClassicHttpResponse) client.execute(request);
            InputStream is = response.getEntity().getContent();
            return mapper.readValue(is, Pago.class);
        }
    }  
    
    //Put actualizar cliente
    public Pago update(int id, Pago p)throws Exception {
        try (CloseableHttpClient client = HttpClients.createDefault()){
            HttpPut request = new HttpPut (BASE_URL + "/api/pagos/" + id);
            if("Pendiete".equals(p.getEstatus()) ){
                String Pagado="Pagado";
                p.setEstatus(Pagado);
            }
           String json = mapper.writeValueAsString(p);
            request.setEntity(EntityBuilder.create()
                    .setText(json)
                    .setContentType(ContentType.APPLICATION_JSON)
                    .build()
            );

            ClassicHttpResponse response = (ClassicHttpResponse) client.execute(request);
            InputStream is = response.getEntity().getContent();
            return mapper.readValue(is, Pago.class);
        }
    }
    
    //Delete eleminar cliente
    public void deletePago(int id) throws Exception {
        try (CloseableHttpClient client = HttpClients.createDefault()){
            HttpDelete request = new HttpDelete(BASE_URL+ "/api/pagos/" + id);
            client.execute(request).close();
        }
    }
}
