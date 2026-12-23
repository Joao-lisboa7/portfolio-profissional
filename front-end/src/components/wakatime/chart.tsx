/*
 * Trimmed from the shadcn/ui chart template. It lives here, outside components/ui,
 * until the design system adopts it (AD-015). Only what the dashboard uses is kept.
 */
import type { ComponentProps, CSSProperties, ReactNode } from 'react';
import * as RechartsPrimitive from 'recharts';
import { cn } from '@/lib/utils';

export type ChartConfig = Record<string, { label: ReactNode; color: string }>;

interface ChartContainerProps extends ComponentProps<'div'> {
  config: ChartConfig;
  children: ComponentProps<typeof RechartsPrimitive.ResponsiveContainer>['children'];
  initialDimension?: { width: number; height: number };
}

/** Exposes each series colour as --color-<key> and sizes the chart to its box. */
export function ChartContainer({
  config,
  className,
  children,
  initialDimension = { width: 320, height: 200 },
  style,
  ...props
}: ChartContainerProps) {
  const colors = Object.fromEntries(
    Object.entries(config).map(([key, { color }]) => [`--color-${key}`, color]),
  );

  return (
    <div
      data-slot="chart"
      className={cn(
        'flex aspect-video justify-center text-xs [&_.recharts-sector]:outline-hidden [&_.recharts-surface]:outline-hidden',
        className,
      )}
      style={{ ...colors, ...style } as CSSProperties}
      {...props}
    >
      <RechartsPrimitive.ResponsiveContainer initialDimension={initialDimension}>
        {children}
      </RechartsPrimitive.ResponsiveContainer>
    </div>
  );
}

interface ChartTooltipContentProps {
  /* Filled in by Recharts when the element is passed to <Tooltip content>. */
  active?: boolean;
  payload?: { name?: string | number; value?: unknown }[];
  /** The category under the pointer, shown as a title when formatLabel is given. */
  label?: string | number;
  formatLabel?: (label: string) => string;
  config: ChartConfig;
  formatValue?: (value: number) => string;
}

export function ChartTooltipContent({
  active,
  payload,
  config,
  formatValue = String,
  label,
  formatLabel,
}: ChartTooltipContentProps) {
  if (!active || !payload?.length) return null;

  return (
    <div className="grid gap-1.5 rounded-sm border border-zinc-700 bg-zinc-950 px-2.5 py-1.5 text-xs shadow-xl">
      {formatLabel && <p className="text-zinc-100">{formatLabel(String(label))}</p>}
      {payload.map((item) => {
        const key = String(item.name);
        return (
          <div key={key} className="flex items-center gap-2">
            <span
              className="size-2.5 rounded-[2px]"
              style={{ background: config[key]?.color }}
              aria-hidden="true"
            />
            <span className="text-zinc-400">{config[key]?.label ?? key}</span>
            <span className="ml-auto font-mono text-zinc-100">{formatValue(Number(item.value))}</span>
          </div>
        );
      })}
    </div>
  );
}
