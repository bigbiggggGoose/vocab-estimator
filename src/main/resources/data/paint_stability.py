import pandas as pd
import matplotlib.pyplot as plt
import matplotlib.pyplot as plt
import matplotlib
matplotlib.rcParams['font.sans-serif'] = ['SimHei']  # 使用黑体
matplotlib.rcParams['axes.unicode_minus'] = False    # 正常显示负号
# 读取数据
csv_path = "D:/wjj最新1/batch_result.csv"  # 请根据实际路径调整
df = pd.read_csv(csv_path)

# 转换比例为字符串用于分组显示
df['proportion'] = df['proportion'].astype(str) + "%"

# 折线图：平均估算词汇量 vs 测试样本长度（按比例分组）
plt.figure(figsize=(10, 5))
for label, group in df.groupby('proportion'):
    plt.plot(group['length'], group['average'], marker='o', label=f'比例: {label}')
plt.title("平均估算词汇量 vs 测试长度")
plt.xlabel("测试样本长度")
plt.ylabel("平均估算词汇量")
plt.legend()
plt.grid(True)
plt.tight_layout()
plt.show()

# 柱状图：估算方差 vs 测试样本长度
plt.figure(figsize=(10, 5))
bar_width = 8  # 控制柱宽
x_offset = {
    label: i * bar_width / len(df['proportion'].unique()) for i, label in enumerate(df['proportion'].unique())
}
for label, group in df.groupby('proportion'):
    plt.bar(group['length'] + x_offset[label], group['variance'],
            width=bar_width / len(x_offset), label=f'比例: {label}', alpha=0.7)
plt.title("估算方差 vs 测试长度")
plt.xlabel("测试样本长度")
plt.ylabel("估算方差")
plt.legend()
plt.grid(axis='y')
plt.tight_layout()
plt.show()
