package com.anip.pengembalian_service.service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.anip.pengembalian_service.model.Pengembalian;
import com.anip.pengembalian_service.repository.PengembalianRepository;
import com.anip.pengembalian_service.vo.Anggota;
import com.anip.pengembalian_service.vo.Buku;
import com.anip.pengembalian_service.vo.Peminjaman;
import com.anip.pengembalian_service.vo.ResponseTemplate;

@Service
public class PengembalianService {

    @Autowired
    private PengembalianRepository pengembalianRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private DiscoveryClient discoveryClient;

    // ===============================
    // GET ALL
    // ===============================
    public List<Pengembalian> getAllPengembalians() {
        return pengembalianRepository.findAll();
    }

    // ===============================
    // GET BY ID
    // ===============================
    public Pengembalian getPengembalianById(Long id) {
        return pengembalianRepository.findById(id).orElse(null);
    }

    // ===============================
    // CREATE
    // ===============================
    public Pengembalian createPengembalian(Pengembalian pengembalian) throws ParseException {

        Peminjaman peminjaman = getPeminjaman(pengembalian.getPeminjamanId());

        if (peminjaman == null) {
            throw new RuntimeException(
                "Data peminjaman tidak ditemukan untuk id: " + pengembalian.getPeminjamanId()
            );
        }

        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");

        Date tanggalKembali = sdf.parse(peminjaman.getTanggalKembali());
        Date tanggalDikembalikan = sdf.parse(pengembalian.getTanggalDikembalikan());

        long selisih = tanggalDikembalikan.getTime() - tanggalKembali.getTime();
        long terlambat = selisih <= 0 ? 0 :
                TimeUnit.DAYS.convert(selisih, TimeUnit.MILLISECONDS);

        double denda = terlambat * 1000;

        pengembalian.setTerlambat(terlambat + " Hari");
        pengembalian.setDenda(denda);

        return pengembalianRepository.save(pengembalian);
    }

    // ===============================
    // DELETE
    // ===============================
    public void deletePengembalian(Long id) {
        pengembalianRepository.deleteById(id);
    }

    // ===============================
    // GET WITH PEMINJAMAN + ANGGOTA + BUKU
    // ===============================
    public List<ResponseTemplate> getPengembalianWithPeminjamanById(Long id) {

        List<ResponseTemplate> responseTemplates = new ArrayList<>();
        Pengembalian pengembalian = getPengembalianById(id);

        if (pengembalian == null) {
            return responseTemplates; // jangan return null
        }

        List<ServiceInstance> instances =
                discoveryClient.getInstances("API-GATEWAY-PUSTAKA");

        if (instances.isEmpty()) {
            throw new RuntimeException("API-GATEWAY-PUSTAKA tidak ditemukan");
        }

        ServiceInstance serviceInstance = instances.get(0);

        Peminjaman peminjaman = restTemplate.getForObject(
                serviceInstance.getUri() + "/api/peminjaman/" + pengembalian.getPeminjamanId(),
                Peminjaman.class
        );

        if (peminjaman == null) {
            throw new RuntimeException("Data peminjaman tidak ditemukan");
        }

        Anggota anggota = restTemplate.getForObject(
                serviceInstance.getUri() + "/api/anggota/" + peminjaman.getAnggotaId(),
                Anggota.class
        );

        Buku buku = restTemplate.getForObject(
                serviceInstance.getUri() + "/api/buku/" + peminjaman.getBukuId(),
                Buku.class
        );

        ResponseTemplate vo = new ResponseTemplate();
        vo.setPengembalian(pengembalian);
        vo.setPeminjaman(peminjaman);
        vo.setAnggota(anggota);
        vo.setBuku(buku);

        responseTemplates.add(vo);
        return responseTemplates;
    }

    // ===============================
    // GET PEMINJAMAN (HELPER)
    // ===============================
    public Peminjaman getPeminjaman(Long id) {
        try {
            List<ServiceInstance> instances =
                    discoveryClient.getInstances("API-GATEWAY-PUSTAKA");

            if (instances.isEmpty()) {
                return null;
            }

            ServiceInstance serviceInstance = instances.get(0);

            return restTemplate.getForObject(
                    serviceInstance.getUri() + "/api/peminjaman/" + id,
                    Peminjaman.class
            );
        } catch (Exception e) {
            return null;
        }
    }
}
