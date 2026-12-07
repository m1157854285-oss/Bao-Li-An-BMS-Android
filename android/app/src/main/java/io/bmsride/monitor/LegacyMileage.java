package io.bmsride.monitor;
/** Manual transfer of an observed lifetime odometer; never manufactures ride records. */
final class LegacyMileage {
 static double absolute(double current, String input) {
  if (!Double.isFinite(current) || current < 0) throw new IllegalArgumentException("当前总里程无效");
  if (input == null || !input.trim().matches("[0-9]+(\\.[0-9]{1,6})?")) throw new IllegalArgumentException("请输入有效公里数，最多6位小数");
  double target=Double.parseDouble(input.trim());
  if (!Double.isFinite(target) || target > 100000000d || target < current) throw new IllegalArgumentException("目标总里程不能低于当前总里程，也不能超过1亿公里");
  return target;
 }
}
