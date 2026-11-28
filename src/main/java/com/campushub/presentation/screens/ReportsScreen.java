package com.campushub.presentation.screens;

import com.campushub.presentation.components.BadgeKind;
import com.campushub.presentation.components.Buttons;
import com.campushub.presentation.components.Card;
import com.campushub.presentation.components.ChipGroup;
import com.campushub.presentation.components.Layouts;
import com.campushub.presentation.components.PageHeader;
import com.campushub.presentation.components.StatCard;
import com.campushub.presentation.demo.ReportData;
import com.campushub.presentation.navigation.AppContext;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Map;

/** Screen 17 – Utilization Reports (administrator). All figures come from {@link ReportData} (simulated). */
public class ReportsScreen extends BaseScreen {

    private final VBox content = new VBox(20);
    private String range = "Last 30 days";

    public ReportsScreen(AppContext ctx) {
        super(ctx);
    }

    @Override
    public void build(Object param) {
        getChildren().add(new PageHeader("Utilization Reports",
                "How campus resources are used, cancelled and missed.",
                Buttons.secondary("Export report", "download", () ->
                        toast("Export is simulated in the GUI phase.", BadgeKind.INFO))));
        ChipGroup<String> ranges = new ChipGroup<>();
        for (String r : ReportData.RANGES) {
            ranges.add(r, r);
        }
        ranges.select(range);
        ranges.valueProperty().addListener((obs, o, n) -> {
            range = n;
            render();
        });
        getChildren().addAll(ranges, content);
        render();
    }

    private void render() {
        ReportData d = ReportData.forRange(range);
        content.getChildren().clear();

        HBox stats = new HBox(18,
                stat("chart", "Overall utilization", d.utilizationPercent() + "%", BadgeKind.PRIMARY),
                stat("clipboard", "Total bookings", String.valueOf(d.totalBookings()), BadgeKind.INFO),
                stat("x-circle", "Cancellation rate", d.cancellationRatePercent() + "%", BadgeKind.DANGER),
                stat("alert", "No-show rate", d.noShowRatePercent() + "%", BadgeKind.WARNING));
        content.getChildren().add(stats);

        Card utilization = new Card("Utilization by category (%)");
        utilization.getChildren().add(barChart(d.utilizationByCategory(), false));

        Card trend = new Card("Reservations over time");
        trend.getChildren().add(trendChart(d));

        Card top = new Card("Most frequently reserved resources");
        top.getChildren().add(barChart(d.topResources(), true));

        Card cancellations = new Card("Cancellation reasons");
        cancellations.getChildren().add(pie(d.cancellationReasons()));

        Card noShows = new Card("No-shows by category");
        noShows.getChildren().add(barChart(d.noShowsByCategory(), false));

        content.getChildren().addAll(
                Layouts.equalRow(20, utilization, trend),
                Layouts.equalRow(20, top, cancellations),
                Layouts.equalRow(20, noShows, frequentCancellers()));
    }

    private StatCard stat(String icon, String label, String value, BadgeKind kind) {
        StatCard card = new StatCard(icon, label, value, null, kind);
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    private Card frequentCancellers() {
        Card card = new Card("Frequent cancellations");
        card.getChildren().add(Layouts.muted("Users with the most cancellations in this period (simulated)."));
        String[][] rows = {{"Obama Elmasry", "7"}, {"Bahgat Saber", "5"}, {"Tamer Elgayar", "3"}};
        for (String[] r : rows) {
            card.getChildren().add(Layouts.keyValue(r[0], r[1] + " cancellations"));
        }
        return card;
    }

    private BarChart<String, Number> barChart(Map<String, Integer> data, boolean wide) {
        CategoryAxis x = new CategoryAxis();
        NumberAxis y = new NumberAxis();
        BarChart<String, Number> chart = new BarChart<>(x, y);
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setPrefHeight(280);
        chart.setMinHeight(280);
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        data.forEach((k, v) -> series.getData().add(new XYChart.Data<>(k, v)));
        chart.getData().add(series);
        if (wide) {
            x.setTickLabelRotation(-15);
        }
        return chart;
    }

    private LineChart<String, Number> trendChart(ReportData d) {
        CategoryAxis x = new CategoryAxis();
        NumberAxis y = new NumberAxis();
        LineChart<String, Number> chart = new LineChart<>(x, y);
        chart.setAnimated(false);
        chart.setPrefHeight(280);
        chart.setMinHeight(280);
        XYChart.Series<String, Number> reservations = new XYChart.Series<>();
        reservations.setName("Reservations");
        XYChart.Series<String, Number> cancelled = new XYChart.Series<>();
        cancelled.setName("Cancellations");
        for (int i = 0; i < d.trendLabels().size(); i++) {
            reservations.getData().add(new XYChart.Data<>(d.trendLabels().get(i), d.trendReservations().get(i)));
            cancelled.getData().add(new XYChart.Data<>(d.trendLabels().get(i), d.trendCancellations().get(i)));
        }
        chart.getData().addAll(reservations, cancelled);
        return chart;
    }

    private PieChart pie(Map<String, Integer> data) {
        PieChart chart = new PieChart();
        data.forEach((k, v) -> chart.getData().add(new PieChart.Data(k, v)));
        chart.setAnimated(false);
        chart.setLabelsVisible(false);
        chart.setPrefHeight(280);
        chart.setMinHeight(280);
        return chart;
    }
}
