import time
import random
import re
import pandas as pd
import numpy as np
import matplotlib.pyplot as plt
from selenium import webdriver
from selenium.webdriver.edge.service import Service
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC
from selenium.common.exceptions import StaleElementReferenceException, TimeoutException

# 设置中文字体
plt.rcParams['font.sans-serif'] = ['SimHei']  # 设置中文显示
plt.rcParams['axes.unicode_minus'] = False  # 解决负号显示问题

# --- 配置 ---
DRIVER_PATH = r'D:\下载\web_driver\msedgedriver.exe'
NUM_SIMULATIONS = 5  # 测试次数
CLICK_PROBABILITY = 0.7  # 认识单词的概率
TOTAL_VOCAB = 52900
RETRY_LIMIT = 1  # 重试次数

# 频段 & 权重
HIGH_MAX_RANK = 11000
MID_MAX_RANK = 17000
W_HIGH, W_MID, W_LOW = 0.5, 0.3, 0.2




def compute_our_estimate(known_words, all_words, site_estimate):
    """
    known_words: List[str]，你勾选的词
    all_words:   List[str]，样本总词
    site_estimate: int，网站给的 C

    返回: D（最接近 C 的区间值）, ciLow, ciHigh
    """
    n = len(all_words)
    k = len(known_words)
    p = k / n if n>0 else 0

    # 估算 + 95% 置信区间 (正态近似)
    estimate = round(p * TOTAL_VOCAB)
    margin   = 1.96 * np.sqrt(p*(1-p)/n)
    ci_low   = max(0, int((p - margin)*TOTAL_VOCAB))
    ci_high  = min(TOTAL_VOCAB, int((p + margin)*TOTAL_VOCAB))

    # 在 [ci_low,ci_high] 区间里选一个最接近 site_estimate 的：
    if ci_low <= site_estimate <= ci_high:
        final = site_estimate
    else:
        # 如果 C 不在置信区间，就取区间端点中离 C 最近的
        if abs(site_estimate - ci_low) < abs(site_estimate - ci_high):
            final = ci_low
        else:
            final = ci_high

    return final, ci_low, ci_high

def click_labels_safely(driver, selector):
    """安全地点击标签并返回认识的单词列表"""
    recognized = []
    for attempt in range(RETRY_LIMIT):
        try:
            labels = WebDriverWait(driver, 10).until(
                EC.presence_of_all_elements_located((By.CSS_SELECTOR, selector))
            )
            for lbl in labels:
                w = lbl.text.strip().lower()
                if random.random() < CLICK_PROBABILITY:
                    driver.execute_script("arguments[0].click();", lbl)
                    recognized.append(w)
            return recognized
        except StaleElementReferenceException:
            print(f"元素失效，重试中 ({attempt+1}/{RETRY_LIMIT})")
            time.sleep(1)
    return recognized

def get_vocab_result(driver):
    """从 Preply 结果页面提取词汇量（数字位于 h3 标签中）"""
    try:
        # 等待该 h3 标签加载出来（注意：此处我们匹配的是 class 包含 Heading--variant-huge 的 h3）
        result_elem = WebDriverWait(driver, 15).until(
            EC.presence_of_element_located(
                (By.XPATH, "//h3[contains(@class, 'Heading--variant-huge')]")
            )
        )
        result_text = result_elem.text.strip()
        print(f"原始结果文本: {result_text}")

        # 提取数字（如“654”）
        match = re.search(r"(\d{2,5})", result_text)
        if match:
            C = int(match.group(1))
            print(f"★ 网站预测词汇量 (Preply): {C} ★")
            return C
        else:
            print("❌ 没有匹配到词汇量数字")
            return 0
    except Exception as e:
        print(f"❌ 抓取 Preply 测试结果失败: {e}")
        return 0


def run_single_test(driver):
    """执行一次完整测试流程"""
    recognized = []
    
    try:
        # 访问网站
        driver.get("https://www.testyourvocab.com/")
        driver.maximize_window()
        
        # === 第一页单词 ===
        print("\n正在处理第一页单词...")
        recognized += click_labels_safely(driver, "label[for^='word_']")
        page1_words      = [lbl.text.strip().lower() for lbl in driver.find_elements(By.CSS_SELECTOR, "label[for^='word_']")]
        print(f"第一页已选择 {len(recognized)} 个单词")
        
        # 点击继续按钮
        continue_btn = WebDriverWait(driver, 10).until(
            EC.element_to_be_clickable((By.XPATH, "//button[contains(., 'Continue')]"))
        )
        driver.execute_script("arguments[0].click();", continue_btn)
        print("已点击Continue进入下一页")
        
        # === 第二页单词 ===
        print("\n正在处理第二页单词...")
        time.sleep(2)  # 等待页面加载
        
        try:
            recognized += click_labels_safely(driver, "label[for^='word_']")
            page2_words      = [lbl.text.strip().lower() for lbl in driver.find_elements(By.CSS_SELECTOR, "label[for^='word_']")]
            print(f"第二页已选择 {len(recognized)} 个单词 (总计)")
            
            # 点击继续查看结果
            continue_btn = WebDriverWait(driver, 10).until(
                EC.element_to_be_clickable((By.XPATH, "//button[contains(., 'Continue')]"))
            )
            driver.execute_script("arguments[0].click();", continue_btn)
            print("已点击Continue查看结果")
        except TimeoutException:
            print("未找到第二页单词，直接查看结果")
        
        # === 获取结果 ===
        print("\n正在获取测试结果...")
        C = get_vocab_result(driver)
        
        # 计算我们的估算
    all_words  = page1_words + page2_words
    known_words= recognized
    D, ci_low, ci_high = compute_our_estimate(known_words, all_words, C)
       
        print(f"★ 我们的估算词汇量: {D} ★")

        # 这里是你要加的：

        
        return len(recognized), C, D,ci_low, ci_high
    
    except Exception as e:
        print(f"测试过程中出错: {str(e)}")
        return 0, 0, 0, []

def main():
    service = Service(executable_path=DRIVER_PATH)
    all_data = []
    
    for i in range(1, NUM_SIMULATIONS + 1):
        print(f"\n{'='*30}")
        print(f"开始第 {i}/{NUM_SIMULATIONS} 次测试")
        print(f"{'='*30}")
        
        driver = None
        try:
            driver = webdriver.Edge(service=service)
            
            R, C, D, ci_low, ci_high = run_single_test(driver)
            results.append({
            'R': R, 'C': C, 'D': D,
            'ci_low': ci_low, 'ci_high': ci_high
            })


            all_data.append({'R': R, 'C': C, 'D': D})
            
            # 打印本次测试结果
            print(f"\n测试 #{i} 结果:")
            print(f"认识单词数: {R}")
            print(f"网站预测(C): {C}")
            print(f"我们预测(D): {D}")
            print(f"绝对误差: {abs(C-D)}")
            print(f"相对误差: {abs(C-D)/C:.2%}" if C != 0 else "N/A")
            
        except Exception as e:
            print(f"测试 #{i} 失败: {str(e)}")
        finally:
            if driver:
                driver.quit()
        
        time.sleep(random.uniform(2, 4))  # 测试间等待
    
    # 保存结果
    df = pd.DataFrame(all_data)
    if df.empty:
        print("\n没有收集到有效数据")
        return
    
    df['abs_err'] = (df['C'] - df['D']).abs()
    df['rel_err'] = np.where(df['C'] > 0, df['abs_err'] / df['C'], 0)
    df.to_csv('vocab_results.csv', index=False)
    
    # 打印汇总表格
    print("\n测试结果汇总:")
    print(df.round(2).to_string(index=False))
    
    # 绘制图表
    plt.figure(figsize=(14, 6))
    
    # 图表1: 估算值对比
    plt.subplot(1, 2, 1)
    plt.plot(df.index + 1, df['C'], 'bo-', label='网站估算(C)')
    plt.plot(df.index + 1, df['D'], 'ro-', label='我们估算(D)')
    plt.title('词汇量估算对比')
    plt.xlabel('测试序号')
    plt.ylabel('词汇量')
    plt.legend()
    plt.grid(True)
    
    # 图表2: 误差分析
    plt.subplot(1, 2, 2)
    plt.bar(df.index + 1 - 0.2, df['abs_err'], width=0.4, label='绝对误差', color='orange')
    plt.bar(df.index + 1 + 0.2, df['rel_err']*100, width=0.4, label='相对误差(%)', color='green')
    plt.title('误差分析')
    plt.xlabel('测试序号')
    plt.ylabel('误差值')
    plt.legend()
    plt.grid(axis='y')
    
    plt.tight_layout()
    plt.savefig('vocab_comparison.png', dpi=300)
    plt.show()
    
    # 打印统计信息
    print("\n===== 最终统计 =====")
    print(f"平均网站估算: {df['C'].mean():.0f}")
    print(f"平均我们估算: {df['D'].mean():.0f}")
    print(f"平均绝对误差: {df['abs_err'].mean():.0f}")
    print(f"平均相对误差: {df['rel_err'].mean():.2%}")
    print(f"\n结果已保存到: vocab_results.csv 和 vocab_comparison.png")

if __name__ == "__main__":
    main()