package id.ac.upb.asetpinjam.api.error;

import id.ac.upb.asetpinjam.api.aset.AsetSudahAdaException;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import id.ac.upb.asetpinjam.api.peminjaman.PeminjamanTidakDitemukanException;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Minggu 12-14: satu tempat memetakan exception ke respons HTTP berbentuk KesalahanApi.
 *
 * <p>Pemetaan:
 * AsetTidakDitemukanException / PeminjamanTidakDitemukanException -> 404;
 * AsetSudahAdaException / PeminjamanBentrokException / StatusTidakSahException -> 409;
 * KuotaHabisException / IllegalArgumentException -> 400;
 * MethodArgumentNotValidException (validasi @Valid) -> 400 dengan "kesalahan" per field.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({AsetTidakDitemukanException.class, PeminjamanTidakDitemukanException.class})
    public ResponseEntity<KesalahanApi> tanganiTidakDitemukan(RuntimeException ex) {
        return buatRespons(HttpStatus.NOT_FOUND, ex.getMessage(), Map.of());
    }

    @ExceptionHandler({
        AsetSudahAdaException.class,
        PeminjamanBentrokException.class,
        StatusTidakSahException.class
    })
    public ResponseEntity<KesalahanApi> tanganiKonflik(RuntimeException ex) {
        return buatRespons(HttpStatus.CONFLICT, ex.getMessage(), Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<KesalahanApi> tanganiValidasi(MethodArgumentNotValidException ex) {
        Map<String, String> kesalahan = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            kesalahan.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        return buatRespons(HttpStatus.BAD_REQUEST, "Validasi input gagal", Map.copyOf(kesalahan));
    }

    @ExceptionHandler({IllegalArgumentException.class, KuotaHabisException.class})
    public ResponseEntity<KesalahanApi> tanganiArgumenTidakValid(RuntimeException ex) {
        return buatRespons(HttpStatus.BAD_REQUEST, ex.getMessage(), Map.of());
    }

    private static ResponseEntity<KesalahanApi> buatRespons(
            HttpStatus status, String pesan, Map<String, String> kesalahan) {
        return ResponseEntity.status(status)
                .body(new KesalahanApi(status.value(), pesan, kesalahan));
    }
}
