package dashboard;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Analytics Dashboard — a self-contained Spring Boot app that exposes metrics
 * over a REST API and serves a Chart.js front-end from /static.
 *
 * Kept in a single file for readability. In a larger project the controller,
 * service and models would live in their own packages (controller/, service/,
 * model/) — the same layout used in my primetrade-task-api repo.
 */
@SpringBootApplication
@RestController
public class DashboardApplication {

    public static void main(String[] args) {
        SpringApplication.run(DashboardApplication.class, args);
    }

    /** Headline KPIs shown in the summary cards. */
    @GetMapping("/api/v1/metrics/summary")
    public Summary summary() {
        return new Summary(128_450, 3_920, 4.7, 62.0);
    }

    /** Daily revenue for the last N days (defaults to 14) — drives the line chart. */
    @GetMapping("/api/v1/metrics/revenue")
    public List<DailyPoint> revenue(@RequestParam(defaultValue = "14") int days) {
        List<DailyPoint> points = new ArrayList<>();
        Random random = new Random(42); // fixed seed => stable demo data
        double value = 4_000;
        LocalDate day = LocalDate.now().minusDays(days - 1L);
        for (int i = 0; i < days; i++) {
            value += random.nextInt(1_400) - 550;
            value = Math.max(1_500, value);
            points.add(new DailyPoint(day.plusDays(i).toString(), Math.round(value)));
        }
        return points;
    }

    /** Traffic split by channel — drives the doughnut chart. */
    @GetMapping("/api/v1/metrics/channels")
    public List<ChannelShare> channels() {
        return List.of(
                new ChannelShare("Organic", 42),
                new ChannelShare("Direct", 26),
                new ChannelShare("Referral", 18),
                new ChannelShare("Social", 14));
    }

    // --- lightweight response models (Java records) ---
    public record Summary(long revenue, long users, double rating, double conversion) {}
    public record DailyPoint(String date, long revenue) {}
    public record ChannelShare(String channel, int percent) {}
}
