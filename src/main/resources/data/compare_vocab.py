import numpy as np
import matplotlib.pyplot as plt
from scipy.stats import norm

# ===== 配置参数 =====
TOTAL_VOCAB = 45000  # 网站词库大小:cite[6]:cite[8]
PHASE1_WORDS = 40
PHASE2_WORDS = 120
SIMULATIONS = 100  # 模拟次数

# ===== 1. 模拟testyourvocab.com测试流程 =====
def simulate_test(true_vocab_size):
    """模拟单次测试：生成单词表，用户打钩，返回Ri, Ui, Ci"""
    # 生成词频排序的词库 (1=最高频, 45000=最低频)
    word_ranks = np.arange(1, TOTAL_VOCAB + 1)
    
    # --- 第一阶段：40个分层抽样单词 ---
    # 对数均匀抽样覆盖全难度:cite[6]:cite[10]
    phase1_indices = np.logspace(0, np.log10(TOTAL_VOCAB), PHASE1_WORDS, dtype=int) - 1
    phase1_words = word_ranks[phase1_indices]
    
    # 用户认识概率：高频词认识概率高，低频词概率低
    know_probs = np.exp(-0.00005 * phase1_words)  # 指数衰减模拟认知概率
    user_answers_phase1 = np.random.rand(PHASE1_WORDS) < know_probs
    Ri_phase1 = np.sum(user_answers_phase1)
    
    # --- 确定第二阶段单词区间 ---
    # 根据第一阶段正确率定位难度区间:cite[1]:cite[6]
    user_level = int(Ri_phase1 / PHASE1_WORDS * TOTAL_VOCAB)  # 预估用户水平
    start_rank = max(1, user_level - 5000)
    end_rank = min(TOTAL_VOCAB, user_level + 5000)
    
    # --- 第二阶段：120个区间内随机单词 ---
    phase2_indices = np.random.choice(np.arange(start_rank, end_rank), PHASE2_WORDS, replace=False)
    phase2_words = word_ranks[phase2_indices]
    know_probs_phase2 = np.exp(-0.00005 * phase2_words)
    user_answers_phase2 = np.random.rand(PHASE2_WORDS) < know_probs_phase2
    Ri_phase2 = np.sum(user_answers_phase2)
    
    # --- 网站预测词汇量Ci ---
    Ri_total = Ri_phase1 + Ri_phase2
    Ui_total = (PHASE1_WORDS + PHASE2_WORDS) - Ri_total
    p_total = Ri_total / (PHASE1_WORDS + PHASE2_WORDS)
    Ci = int(p_total * TOTAL_VOCAB)  # 网站算法简化版:cite[6]:cite[10]
    
    return Ri_total, Ui_total, Ci

# ===== 2. 实现你的估计算法 =====
def estimate_vocabulary(Ri, Ui):
    """基于Ri和Ui计算词汇量Di（Java算法Python版）"""
    n = Ri + Ui
    if n == 0:
        return 0
    p = Ri / n
    TOTAL_JAVA = 52941  # 你代码中的词表总量
    Di = int(p * TOTAL_JAVA)
    return Di

# ===== 3. 执行100次模拟 =====
results = []
for i in range(SIMULATIONS):
    true_vocab = np.random.randint(3000, 35000)  # 随机生成用户真实词汇量
    Ri, Ui, Ci = simulate_test(true_vocab)
    Di = estimate_vocabulary(Ri, Ui)
    bias = abs(Ci - Di) / Ci if Ci > 0 else 0
    results.append((Ri, Ui, Ci, Di, bias))

# ===== 4. 偏差分析可视化 =====
# 提取数据
Ci_list = [r[2] for r in results]
Di_list = [r[3] for r in results]
bias_list = [r[4] for r in results]

# 折线图：Ci vs Di
plt.figure(figsize=(12, 6))
plt.plot(Ci_list, label='TestYourVocab (Ci)')
plt.plot(Di_list, label='Java Algorithm (Di)')
plt.xlabel('Simulation Index')
plt.ylabel('Vocabulary Size')
plt.title('Ci vs Di over 100 Simulations')
plt.legend()
plt.grid(True)
plt.savefig('ci_vs_di.png')
plt.show()

# 箱线图：相对偏差分布
plt.figure(figsize=(10, 6))
plt.boxplot(bias_list, vert=True, patch_artist=True)
plt.ylabel('Relative Bias |Ci-Di|/Ci')
plt.title('Distribution of Relative Bias (n=100)')
plt.savefig('bias_distribution.png')
plt.show()

# 统计摘要
print(f"平均偏差: {np.mean(bias_list):.2%}")
print(f"最大偏差: {np.max(bias_list):.2%}")
print(f"偏差>15%的比例: {sum(b > 0.15 for b in bias_list)}%")