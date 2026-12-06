package ro.unidocs.fragrancevault.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ro.unidocs.fragrancevault.model.*;
import ro.unidocs.fragrancevault.persistence.VaultCollectionRepository;

@Component
public class DataSeeder implements CommandLineRunner {
    private final VaultCollectionRepository collectionRepository;

    public DataSeeder(VaultCollectionRepository collectionRepository) {
        this.collectionRepository = collectionRepository;
    }

    @Override
    public void run(String... args) {
        if (this.collectionRepository.count() > 0) {
            return;
        }

        VaultCollection vault = new VaultCollection(
                "2026 Fragrance Wardrobe",
                "Seasonal rotation and layering combos organized by weather and occasion"
        );

        // 1. Warm Weather & Daily Drivers
        VaultGroup warmWeather = new VaultGroup("Warm Weather & Daily Drivers", "SEASON");

        VaultGroup neroliTea = new VaultGroup("Daily Signature: Neroli & Oolong Tea", "COMBO");
        neroliTea.add(new OlfactoryNote("Bergamot, blood orange, crisp neroli and soothing oolong tea base (7-8h longevity)"));
        neroliTea.add(new BottlePhoto("/images/bottle-citrus.svg", "Neroli Amara + Wulong Cha"));
        neroliTea.add(new SpraySpec("Van Cleef & Arpels Neroli Amara", 3));
        neroliTea.add(new BottleValue("Van Cleef & Arpels Neroli Amara", 165.0));
        neroliTea.add(new SpraySpec("Nishane Wulong Cha", 2));
        neroliTea.add(new BottleValue("Nishane Wulong Cha", 195.0));

        VaultGroup mintCitrus = new VaultGroup("High Heat: Garden Mint & Finger Lime", "COMBO");
        mintCitrus.add(new OlfactoryNote("Fresh garden mint, basil, Australian finger lime and vibrant ginger"));
        mintCitrus.add(new BottlePhoto("/images/bottle-citrus.svg", "Torino 21 + Bohemian Lime"));
        mintCitrus.add(new SpraySpec("Xerjoff Torino 21", 3));
        mintCitrus.add(new BottleValue("Xerjoff Torino 21", 210.0));
        mintCitrus.add(new SpraySpec("Goldfield & Banks Bohemian Lime", 2));
        mintCitrus.add(new BottleValue("Goldfield & Banks Bohemian Lime", 155.0));

        warmWeather.add(neroliTea);
        warmWeather.add(mintCitrus);

        // 2. Transitional & Rainy Days
        VaultGroup rainyDays = new VaultGroup("Transitional & Rainy Days", "SEASON");

        VaultGroup cozySandalwood = new VaultGroup("Overcast: Cardamom, Fig & Black Tea", "COMBO");
        cozySandalwood.add(new OlfactoryNote("Warm cardamom, black tea, realistic green fig and creamy sandalwood"));
        cozySandalwood.add(new BottlePhoto("/images/bottle-amber.svg", "Gris Charnel + Riviera Verbena"));
        cozySandalwood.add(new SpraySpec("BDK Gris Charnel", 3));
        cozySandalwood.add(new BottleValue("BDK Gris Charnel", 215.0));
        cozySandalwood.add(new SpraySpec("Nicolai Riviera Verbena", 2));
        cozySandalwood.add(new BottleValue("Nicolai Riviera Verbena", 145.0));

        rainyDays.add(cozySandalwood);

        // 3. Cold Weather & Evening
        VaultGroup coldEvening = new VaultGroup("Cold Weather & Evening", "SEASON");

        VaultGroup honeySpiced = new VaultGroup("Evening Out: Honeyed Tobacco & Spiced Vanilla", "COMBO");
        honeySpiced.add(new OlfactoryNote("Lavender, honey, tobacco leaf layered with gingered cardamom and spiced vanilla"));
        honeySpiced.add(new BottlePhoto("/images/bottle-amber.svg", "Naxos + Ani"));
        honeySpiced.add(new SpraySpec("Xerjoff Naxos", 2));
        honeySpiced.add(new BottleValue("Xerjoff Naxos", 240.0));
        honeySpiced.add(new SpraySpec("Nishane Ani", 2));
        honeySpiced.add(new BottleValue("Nishane Ani", 225.0));

        VaultGroup darkGourmand = new VaultGroup("Late Night: Coffee, Iris & Dark Resins", "COMBO");
        darkGourmand.add(new OlfactoryNote("Roasted coffee-amaretto paired with powdery iris and bold mango-amber accents"));
        darkGourmand.add(new BottlePhoto("/images/bottle-dark.svg", "Amore Caffe + Dior Homme Intense"));
        darkGourmand.add(new SpraySpec("Mancera Amore Caffe", 2));
        darkGourmand.add(new BottleValue("Mancera Amore Caffe", 140.0));
        darkGourmand.add(new SpraySpec("Dior Homme Intense", 2));
        darkGourmand.add(new BottleValue("Dior Homme Intense", 150.0));

        coldEvening.add(honeySpiced);
        coldEvening.add(darkGourmand);

        vault.add(warmWeather);
        vault.add(rainyDays);
        vault.add(coldEvening);

        this.collectionRepository.save(vault);
    }
}
