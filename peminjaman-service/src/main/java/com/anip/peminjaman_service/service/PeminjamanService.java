package com.anip.peminjaman_service.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.anip.peminjaman_service.model.Peminjaman;
import com.anip.peminjaman_service.repository.PeminjamanRepository;
import com.anip.peminjaman_service.vo.Anggota;
import com.anip.peminjaman_service.vo.Buku;
import com.anip.peminjaman_service.vo.ResponseTemplate;

@Service
public class PeminjamanService {

    @Autowired
    private PeminjamanRepository peminjamanRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private DiscoveryClient discoveryClient;

    // ===============================
    // GET ALL
    // ===============================
    public List<Peminjaman> getAllPeminjaman() {
        return peminjamanRepository.findAll();
    }

    // ===============================
    // GET BY ID
    // ===============================
    public Peminjaman getPeminjamanById(Long id) {
        return peminjamanRepository.findById(id).orElse(null);
    }

    // ===============================
    // GET WITH ANGOTA & BUKU
    // ===============================
    public List<ResponseTemplate> getPeminjamanWithAnggotaBukuById(Long id) {

        List<ResponseTemplate> responseTemplates = new ArrayList<>();
        Peminjaman peminjaman = getPeminjamanById(id);

        if (peminjaman == null) {
            return responseTemplates; // jangan return null
        }

        List<ServiceInstance> instances =
                discoveryClient.getInstances("API-GATEWAY-PUSTAKA");

        if (instances.isEmpty()) {
            throw new RuntimeException("API-GATEWAY-PUSTAKA tidak ditemukan");
        }

        ServiceInstance serviceInstance = instances.get(0);

        Anggota anggota = restTemplate.getForObject(
                serviceInstance.getUri() + "/api/anggota/" + peminjaman.getAnggotaId(),
                Anggota.class
        );

        Buku buku = restTemplate.getForObject(
                serviceInstance.getUri() + "/api/buku/" + peminjaman.getBukuId(),
                Buku.class
        );

        ResponseTemplate vo = new ResponseTemplate();
        vo.setPeminjaman(peminjaman);
        vo.setAnggota(anggota);
        vo.setBuku(buku);

        responseTemplates.add(vo);
        return responseTemplates;
    }

    // ===============================
    // CREATE
    // ===============================
    public Peminjaman createPeminjaman(Peminjaman peminjaman) {
        return peminjamanRepository.save(peminjaman);
    }

    // ===============================
    // DELETE
    // ===============================
    public void deletePeminjaman(Long id) {
        peminjamanRepository.deleteById(id);
    }
}
