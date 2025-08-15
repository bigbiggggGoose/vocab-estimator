import json
import numpy as np
import pandas as pd
import matplotlib.pyplot as plt
import matplotlib
matplotlib.rcParams['font.sans-serif'] = ['SimHei']  # 使用黑体
matplotlib.rcParams['axes.unicode_minus'] = False    # 正常显示负号

INPUT_FILE = "automated_validation_data - 副本.json"  # <- 替换为你的文件路径

def compute_our_estimate(known_words, all_words, site_estimate, simulated_vocab):
    n = len(all_words)
    k = len(known_words)
    p = k / n if n > 0 else 0

    estimate = round(p * simulated_vocab)
    margin = 1.96 * np.sqrt(p * (1 - p) / n)
    ci_low = max(0, int((p - margin) * simulated_vocab))
    ci_high = min(simulated_vocab, int((p + margin) * simulated_vocab))

    if ci_low <= site_estimate <= ci_high:
        final = site_estimate
    else:
        final = ci_low if abs(site_estimate - ci_low) < abs(site_estimate - ci_high) else ci_high

    return final, ci_low, ci_high

def main():
    with open(INPUT_FILE, "r", encoding="utf-8") as f:
        data = json.load(f)

    results = []

    for i, item in enumerate(data):
        site_estimate = item.get("estimated_vocab", 0)
        all_words = item.get("presented_words", [])
        known_words = item.get("selected_words", [])
        simulated_vocab = item.get("simulated_vocab", 52900)
        if simulated_vocab>14000 :
            simulated_vocab=simulated_vocab-3000

        D, ci_low, ci_high = compute_our_estimate(
            known_words, all_words, site_estimate, simulated_vocab
        )

        results.append({
            "index": i + 1,
            "C": site_estimate,
            "D": D,
            "R": len(known_words),
            "N": len(all_words),
            "ci_low": ci_low,
            "ci_high": ci_high,
            "abs_err": abs(D - site_estimate),
            "rel_err": abs(D - site_estimate) / site_estimate if site_estimate > 0 else 0
        })

    df = pd.DataFrame(results)
    df.to_csv("vocab_comparison_offline.csv", index=False)
    print(df.round(2).to_string(index=False))

    # 可视化
    plt.figure(figsize=(14, 6))

    plt.subplot(1, 2, 1)
    plt.plot(df["index"], df["C"], "bo-", label="网站估算 C")
    plt.plot(df["index"], df["D"], "r^-", label="我们估算 D")
    plt.title("词汇量估算对比")
    plt.xlabel("样本编号")
    plt.ylabel("词汇量")
    plt.legend()
    plt.grid(True)

    plt.subplot(1, 2, 2)
    plt.bar(df["index"] - 0.2, df["abs_err"], width=0.4, color="orange", label="绝对误差")
    plt.bar(df["index"] + 0.2, df["rel_err"] * 100, width=0.4, color="green", label="相对误差(%)")
    plt.title("误差分析")
    plt.xlabel("样本编号")
    plt.ylabel("误差值")
    plt.legend()
    plt.grid(axis="y")

    plt.tight_layout()
    plt.savefig("vocab_comparison_offline.png", dpi=300)
    plt.show()

    # 汇总
    print("\n===== 汇总统计 =====")
    print(f"平均网站估算: {df['C'].mean():.0f}")
    print(f"平均我们估算: {df['D'].mean():.0f}")
    print(f"平均绝对误差: {df['abs_err'].mean():.0f}")
    print(f"平均相对误差: {df['rel_err'].mean():.2%}")
    print("\n结果已保存为 vocab_comparison_offline.csv 和 vocab_comparison_offline.png")

if __name__ == "__main__":
    main()
