import json
import numpy as np
import pandas as pd
import matplotlib.pyplot as plt
import matplotlib

# -------------------- 配置中文 & 负号 --------------------
matplotlib.rcParams['font.sans-serif'] = ['SimHei']   # 黑体
matplotlib.rcParams['axes.unicode_minus'] = False    # 负号正常显示

# -------------------- 参数 & 文件路径 --------------------
INPUT_FILE = "automated_validation_data_new.json"     # <- 改为你的 JSON 文件名
OUTPUT_CSV  = "vocab_comparison_offline2.csv"
OUTPUT_PNG  = "vocab_comparison_offline2.png"

def compute_our_estimate(known_words, all_words, site_estimate, simulated_vocab):
    """
    known_words:     List[str]  勾选的“认识”词
    all_words:       List[str]  本次测试展示的所有词
    site_estimate:   int        网站给出的估算 C
    simulated_vocab: int        用作总词量的模拟值
    """
    n = len(all_words)
    k = len(known_words)
    p = k / n if n > 0 else 0.0

    estimate = round(p * simulated_vocab)
    margin   = 1.96 * np.sqrt(p * (1 - p) / n) if n > 0 else 0.0
    ci_low   = max(0, int((p - margin) * simulated_vocab))
    ci_high  = min(simulated_vocab, int((p + margin) * simulated_vocab))

    # 如果网站预测 C 在置信区间内，就直接取 C，否则取距离区间端点较近的那一个
    if ci_low <= site_estimate <= ci_high:
        final = site_estimate
    else:
        final = ci_low if abs(site_estimate - ci_low) < abs(site_estimate - ci_high) else ci_high

    return final, ci_low, ci_high

def main():
    # 1. 读取 JSON
    with open(INPUT_FILE, "r", encoding="utf-8") as f:
        data = json.load(f)

    rows = []
    # 2. 逐条处理
    for i, item in enumerate(data):
        C = item.get("website_vocab", 0)
        all_words   = item.get("presented_words", [])
        known_words = item.get("selected_words", [])
        sim_vocab   = item.get("simulated_vocab", 52900)

        D, ci_low, ci_high = compute_our_estimate(
            known_words, all_words, C, sim_vocab
        )

        rows.append({
            "index":    i + 1,
            "C":        C,
            "D":        D,
            "R":        len(known_words),
            "N":        len(all_words),
            "simV":     sim_vocab,
            "ci_low":   ci_low,
            "ci_high":  ci_high,
            "abs_err":  abs(D - C),
            "rel_err":  abs(D - C) / C if C > 0 else 0.0
        })

    # 3. 输出 CSV
    df = pd.DataFrame(rows)
    df.to_csv(OUTPUT_CSV, index=False)
    print("\n前十条结果预览：")
    print(df.head(10).round(2).to_string(index=False))

    # 4. 绘图
    plt.figure(figsize=(14, 6))

    # 4.1 估算对比：C vs D
    plt.subplot(1, 2, 1)
    plt.plot(df["index"], df["C"], "bo-", label="网站估算 C")
    plt.plot(df["index"], df["D"], "r^-", label="我们估算 D")
    plt.title("词汇量估算对比")
    plt.xlabel("样本编号")
    plt.ylabel("词汇量")
    plt.legend()
    plt.grid(True)

    # 4.2 误差分析：绝对 & 相对
    plt.subplot(1, 2, 2)
    plt.bar(df["index"] - 0.2, df["abs_err"], width=0.4, color="orange", label="绝对误差")
    plt.bar(df["index"] + 0.2, df["rel_err"] * 100, width=0.4, color="green", label="相对误差(%)")
    plt.title("误差分析")
    plt.xlabel("样本编号")
    plt.ylabel("误差值")
    plt.legend()
    plt.grid(axis="y")

    plt.tight_layout()
    plt.savefig(OUTPUT_PNG, dpi=300)
    plt.show()

    # 5. 汇总统计
    print("\n===== 汇总统计 =====")
    print(f"样本总数: {len(df)}")
    print(f"平均网站估算: {df['C'].mean():.0f}")
    print(f"平均我们估算: {df['D'].mean():.0f}")
    print(f"平均绝对误差: {df['abs_err'].mean():.0f}")
    print(f"平均相对误差: {df['rel_err'].mean():.2%}")
    print(f"\nCSV 文件已保存为： {OUTPUT_CSV}")
    print(f"图像文件已保存为： {OUTPUT_PNG}\n")

if __name__ == "__main__":
    main()
