package com.travelathon.travel.service;

import com.travelathon.travel.entity.EventCategory;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

@Service
public class ImagePoolService {

    private static final List<String> CONCERT_IMAGES = Arrays.asList(
            "https://images.unsplash.com/photo-1501386761578-eac5c94b800a?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1492684223066-81342ee5ff30?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1524368535928-5b5e00ddc76b?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1533174072545-7a4b6ad7a6c3?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1470229722913-7c0e2dbbafd3?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1515175192010-cf3250992719?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1501281668745-f7f57925c3b4?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1492684223066-81342ee5ff30?auto=format&fit=crop&w=800&q=80",
            "https://plus.unsplash.com/premium_photo-1683127810190-054b7e9eeba5?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1472653816316-3ad6f10a6592?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1506157786151-b8491531f063?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1540039155733-5bb30b53aa14?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1533174072545-7a4b6ad7a6c3?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1504196606672-aef5c9cefc92?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1524368535928-5b5e00ddc76b?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1429962714451-bb934ecdc4ec?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1508700115892-45ecd05ae2ad?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1493225255756-d9584f8606e9?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1516450360452-9312f5e86fc7?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1526478806334-5fd488fcaabc?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1498038432885-c6f3f1b912ee?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1619229666372-3c26c399a4cb?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1482575832494-771f74bf6857?auto=format&fit=crop&w=800&q=80"
    );

    private static final List<String> THEATRE_IMAGES = Arrays.asList(
            "https://images.unsplash.com/photo-1507676184212-d03ab07a01bf?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1513106580091-1d82408b8cd6?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1485846234645-a62644f84728?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1615414047026-802692414b79?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1478147427282-58a87a120781?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1460881680858-30d872d5b530?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1514306191717-452ec28c7814?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1518834107812-67b0b7c58434?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1534447677768-be436bb09401?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1470229722913-7c0e2dbbafd3?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1517457373958-b7bdd4587205?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1472653816316-3ad6f10a6592?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1460661419201-fd4cecdf8a8b?auto=format&fit=crop&w=800&q=80"
    );

    private static final List<String> SPORTS_IMAGES = Arrays.asList(
            // CRICKET SPECIFIC
            "https://images.unsplash.com/photo-1531415074968-036ba1b575da?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1593341646782-e0b495cff86d?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1624526267942-ab0ff8a3e972?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1531415074968-036ba1b575da?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1589487391730-58f20eb2c308?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1562077772-3bd90403f7f0?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1593766788306-28561086694e?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1607734834519-d8576ae60ea6?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1544698310-74ea9d1c8258?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1519861531473-9200262188bf?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1594470117722-de4b9a02ebed?auto=format&fit=crop&w=800&q=80",
            // GENERAL SPORTS / STADIUMS
            "https://images.unsplash.com/photo-1518063319789-7217e6706b04?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1516731415730-0c607149933a?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1504450758481-7338eba7524a?auto=format&fit=crop&w=800&q=80"
    );

    private static final List<String> RACING_IMAGES = Arrays.asList(
            "https://images.unsplash.com/photo-1547025603-ef800f02690e",
            "https://images.unsplash.com/photo-1560692830-04adc2f31119",
            "https://plus.unsplash.com/premium_photo-1664304747572-1e9730f17cc4",
            "https://images.unsplash.com/photo-1573882077407-90354b357c52",
            "https://images.unsplash.com/photo-1610905376670-5e7e0e8a3cfb",
            "https://plus.unsplash.com/premium_photo-1677993185885-985af6b425c4",
            "https://images.unsplash.com/photo-1541443724873-8ba49db7a737",
            "https://images.unsplash.com/photo-1532958134021-1e8f5f497720",
            "https://images.unsplash.com/photo-1532958134021-1e8f5f497720",
            "https://plus.unsplash.com/premium_photo-1664304747572-1e9730f17cc4",
            "https://plus.unsplash.com/premium_photo-1664304745123-36f04a51acb9",
            "https://images.unsplash.com/photo-1536909526839-8f10e29ba80c",
            "https://images.unsplash.com/photo-1500741236341-1b7a0f91f1f6"
    );

    private static final List<String> STANDUP_IMAGES = Arrays.asList(
            "https://images.unsplash.com/photo-1512117789060-5de1ecef9eb7?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1517457373958-b7bdd4587205?auto=format&fit=crop&w=800&q=80",
            "https://plus.unsplash.com/premium_photo-1705883064233-e56b05f42b07?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1470229722913-7c0e2dbbafd3?auto=format&fit=crop&w=800&q=80"
    );

    private final Random random = new Random();

    public String getRandomImageUrl(EventCategory category) {
        List<String> pool = getPoolForCategory(category);
        if (pool.isEmpty()) {
            return null;
        }
        return pool.get(random.nextInt(pool.size()));
    }

    private List<String> getPoolForCategory(EventCategory category) {
        return switch (category) {
            case CONCERT -> CONCERT_IMAGES;
            case THEATRE -> THEATRE_IMAGES;
            case SPORTS -> SPORTS_IMAGES;
            case RACING -> RACING_IMAGES;
            case STANDUP -> STANDUP_IMAGES;
            default -> List.of();
        };
    }
}