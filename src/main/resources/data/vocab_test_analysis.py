import time
import numpy as np
import pandas as pd
from selenium import webdriver
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.chrome.service import Service
from webdriver_manager.chrome import ChromeDriverManager

# ===== 配置参数 =====
TOTAL_VOCAB = 52941
PHASE1_WORDS = 40
PHASE2_WORDS = 120
RUNS = 100
BASE_URL = 'http://testyourvocab.com'

# ===== 1. Selenium 初始化 =====
def init_driver():
    options = webdriver.ChromeOptions()
    options.add_argument('--headless')
    options.add_argument('--disable-gpu')
    # 自动下载并使用匹配的 ChromeDriver
    service = Service(ChromeDriverManager().install())
    driver = webdriver.Chrome(service=service, options=options)
    driver.set_window_size(1200, 800)
    return driver

# ===== 2. 模拟一次测试并抓取 Ci =====
def run_test(driver):
    driver.get(BASE_URL)
    wait = WebDriverWait(driver, 10)
    wait.until(EC.presence_of_all_elements_located((By.CSS_SELECTOR, '.word-button')))
    buttons = driver.find_elements(By.CSS_SELECTOR, '.word-button')

    phase1_idx = np.logspace(0, np.log10(TOTAL_VOCAB), PHASE1_WORDS, dtype=int) - 1
    for idx in phase1_idx:
        if idx < len(buttons): buttons[idx].click(); time.sleep(0.05)

    driver.find_element(By.CSS_SELECTOR, '.phase1-submit').click(); time.sleep(1)
    wait.until(EC.presence_of_all_elements_located((By.CSS_SELECTOR, '.word-button')))
    buttons2 = driver.find_elements(By.CSS_SELECTOR, '.word-button')

    Ri1 = len(phase1_idx)
    user_level = int(Ri1 / PHASE1_WORDS * TOTAL_VOCAB)
    start_rank = max(1, user_level - 5000)
    end_rank = min(TOTAL_VOCAB, user_level + 5000)

    pool = np.arange(start_rank - 1, end_rank)
    phase2_idx = np.random.choice(pool, PHASE2_WORDS, replace=False)
    for idx in phase2_idx:
        if idx < len(buttons2): buttons2[idx].click(); time.sleep(0.02)

    driver.find_element(By.CSS_SELECTOR, '.phase2-submit').click()
    wait.until(EC.presence_of_element_located((By.ID, 'result-header')))
    ci_text = driver.find_element(By.ID, 'vocab-size').text
    Ci = int(ci_text.strip())
    return Ci, len(phase1_idx) + len(phase2_idx)

# ===== 3. 本地估计算法 =====
def local_estimate(Ri, Ui):
    total = Ri + Ui
    if total == 0: return 0, 0, 0
    p = Ri / total
    est = int(round(p * TOTAL_VOCAB))
    margin = 1.96 * np.sqrt(p * (1 - p) / total)
    low = int(max(0, p - margin) * TOTAL_VOCAB)
    high = int(min(1, p + margin) * TOTAL_VOCAB)
    return est, low, high

# ===== 4. 主流程: 运行 RUNS 次 =====
if __name__ == '__main__':
    driver = init_driver()
    records = []
    for i in range(RUNS):
        Ci, seen = run_test(driver)
        Ri = seen; Ui = PHASE1_WORDS + PHASE2_WORDS - Ri
        Di, ci_low, ci_high = local_estimate(Ri, Ui)
        records.append({'Run': i+1, 'Ri': Ri, 'Ui': Ui, 'Ci': Ci,
                        'Di': Di, 'CI_Low': ci_low, 'CI_High': ci_high,
                        'Error': abs(Ci - Di)})
        print(f"Run {i+1}: Ci={Ci}, Di={Di}, Error={abs(Ci-Di)}")
    driver.quit()
    df = pd.DataFrame(records)
    df.to_csv('simulation_results.csv', index=False)
    print("模拟完成，结果保存在 simulation_results.csv")
