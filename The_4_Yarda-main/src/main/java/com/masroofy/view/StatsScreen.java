package com.masroofy.view;

import com.masroofy.controller.ExpenseController;

import com.masroofy.model.Category;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class StatsScreen extends JPanel implements ExpenseController .Observer{
    private final ExpenseController expenseController;
    private final MainFrame mainFrame;

    private ChartPanel chartPanel;
    public StatsScreen(ExpenseController expenseController, MainFrame mainFrame) {
        this.expenseController = expenseController;
        this.mainFrame = mainFrame;

        // Register as observer so chart refreshes when expenses change
        expenseController.addObserver(this);
        setLayout(new BorderLayout());
        setBackground(new Color(26, 31, 43));
        //Title and back button
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(219, 0, 7));
        topPanel.setOpaque(true);

        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> mainFrame.showScreen("dashboard"));
        topPanel.add(backButton, BorderLayout.WEST);
        backButton.setBackground(new Color(219, 0, 7));
        backButton.setForeground(Color .white);

        JLabel title = new JLabel("Spending Stats", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        title.setForeground(new Color(245, 245, 245));
        topPanel.add(title, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        //Pie Chart
        chartPanel = buildChartPanel();
        chartPanel.setBackground(new Color(43, 47, 58));
        chartPanel.setBorder(BorderFactory.createLineBorder(new Color(212, 175, 55)));
        add(chartPanel, BorderLayout.CENTER);
    }
    private ChartPanel buildChartPanel() {
        // DefaultPieDataset holds the data
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        Map<Category, Double> insights = expenseController.loadSpendingInsights();

        if (insights.isEmpty()){
            // IF there is no expenses yet, show a placeholder
            dataset.setValue("No expenses yet", 100);
        }
        else {
            for (Map.Entry<Category, Double> entry : insights.entrySet()) {
                dataset.setValue(entry.getKey().name(), entry.getValue());
            }
        }
        // ChartFactory.createPieChart creates a ready-made pie chart
        // Parameters: title, dataset, show legend on the side, show tooltips on hover, show URLs
        JFreeChart chart = ChartFactory.createPieChart("Spending by Category", dataset, true, true, false);
        chart.setBackgroundPaint(new Color(43, 47, 58));
        chart.getPlot().setBackgroundPaint(new Color(26, 31, 43));
        chart.getLegend().setBackgroundPaint(new Color(43, 47, 58));
        chart.getLegend().setItemPaint(new Color(245, 245, 245));
        chart.getTitle().setPaint(new Color(245, 245, 245));

        org.jfree.chart.plot.PiePlot plot = (org.jfree.chart.plot.PiePlot) chart.getPlot();
        plot.setInsets(new org.jfree.chart.ui.RectangleInsets(0, 0, 0, 0));
        plot.setShadowPaint(null);
        plot.setOutlinePaint(new Color(212, 175, 55));
        plot.setLabelBackgroundPaint(null);
        plot.setLabelShadowPaint(null);
        plot.setLabelOutlinePaint(null);
        plot.setLabelPaint(new Color(245, 245, 245));

        // ChartPanel wraps the chart so it can be added to a Swing panel
        ChartPanel panel = new ChartPanel(chart);
        panel.setPreferredSize(new Dimension(400, 400));
        panel.setBackground(new Color(26, 31, 43));
        panel.setBorder(null);
        return panel;
    }

    public  void refreshData() {
        //remove the old chart
        remove(chartPanel);
        //build a new chart with updated data
        chartPanel = buildChartPanel();
        //add new chart back to the center of the screen
        add(chartPanel, BorderLayout.CENTER);

        revalidate();
        repaint();
    }

    @Override
    public void onExpensesChanged(){
        refreshData();
    }
}