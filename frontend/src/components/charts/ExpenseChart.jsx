import ReactECharts from "echarts-for-react";
import { useTranslation } from "react-i18next";

// ECharts renders to canvas, so `var(--token)` can't be resolved here -
// these literal values must be kept in sync with the design tokens in index.css.
const CHART_PALETTE = [
  "#1d4ed8", // Cobalt Blue - matches --color-accent
  "#0284c7", // Sky
  "#047857", // Emerald
  "#d97706", // Amber
  "#dc2626", // Red - matches --color-error
  "#0d9488", // Teal
  "#ea580c", // Orange
  "#475569", // Slate
];

const CHART_TEXT_PRIMARY = "#0f172a"; // matches --color-text-primary
const CHART_TEXT_SECONDARY = "#475569"; // matches --color-text-secondary

function ExpenseChart({ data }) {
  const { t } = useTranslation();
  const option = {
    tooltip: {
      show: false,
    },

    series: [
      {
        name: "Expenses",
        type: "pie",
        roseType: "radius",
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 2,
        },
        label: {
          show: false,
          position: "center",
        },
        emphasis: {
          label: {
            show: true,
            formatter: (params) => {
              const name = params.name;
              const value = params.value.toFixed(2);
              const percentLabel = t("finance.percentOfTotal", { percent: params.percent });
              return `{a|${name}}\n{b|$${value}}\n{c|${percentLabel}}`;
            },
            rich: {
              a: {
                color: CHART_TEXT_PRIMARY,
                fontSize: 20,
                fontWeight: 600,
                lineHeight: 28,
              },
              b: {
                color: CHART_TEXT_PRIMARY,
                fontSize: 24,
                fontWeight: 600,
                lineHeight: 36,
                fontFamily: "'IBM Plex Mono', monospace",
              },
              c: { color: CHART_TEXT_SECONDARY, fontSize: 14, lineHeight: 22 },
            },
          },
        },
        labelLine: {
          show: false,
        },
        color: CHART_PALETTE,
        data: data.map((item) => ({
          name: t(`finance.categories.${item.category}`, item.category),
          value: item.totalAmount,
        })),
      },
    ],

    media: [
      {
        query: {
          minWidth: 769,
        },
        option: {
          legend: {
            orient: "vertical",
            left: "right",
            top: "center",
            textStyle: {
              color: CHART_TEXT_SECONDARY,
            },
          },
          series: [
            {
              radius: ["50%", "90%"],
            },
          ],
        },
      },
      {
        query: {
          maxWidth: 768,
        },
        option: {
          legend: {
            orient: "horizontal",
            left: "center",
            top: "bottom",
            textStyle: {
              color: CHART_TEXT_SECONDARY,
            },
          },
          series: [
            {
              radius: ["40%", "70%"],
            },
          ],
        },
      },
    ],
  };

  return (
    <ReactECharts option={option} style={{ height: "400px", width: "100%" }} />
  );
}

export default ExpenseChart;
