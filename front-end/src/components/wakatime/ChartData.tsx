import { useTranslation } from 'react-i18next';

interface ChartDataProps {
  /** Name of the chart the values belong to. */
  title: string;
  columns: string[];
  /** The first cell of each row names it. */
  rows: { key: string; cells: string[] }[];
}

/** The values of a chart as a table, for keyboard and screen reader users. */
export function ChartData({ title, columns, rows }: ChartDataProps) {
  const { t } = useTranslation();

  return (
    <details className="chart-data">
      <summary>{t('statistics.viewData', { chart: title })}</summary>
      <div className="chart-data__scroll" tabIndex={0}>
        <table>
          <caption className="sr-only">{title}</caption>
          <thead>
            <tr>
              {columns.map((column) => (
                <th key={column} scope="col">
                  {column}
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {rows.map(({ key, cells: [head, ...values] }) => (
              <tr key={key}>
                <th scope="row">{head}</th>
                {values.map((value, i) => (
                  <td key={columns[i + 1]}>{value}</td>
                ))}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </details>
  );
}
