package hu.tanulastervezo;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
/** Különböző szabályok szerint választ a nyitott feladatok közül. */
public interface AjanlasiStrategia {
    Optional<Ajanlas> ajanlas(List<Tantargy> tantargyak, int rendelkezesreAlloPerc, LocalDate maiNap);
}
