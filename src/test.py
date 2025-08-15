import csv
import itertools
import time
import random
from selenium import webdriver
from selenium.webdriver.edge.service import Service
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC
from selenium.common.exceptions import TimeoutException, NoSuchElementException

# --- 配置 ---
# Edge WebDriver 的路径
DRIVER_PATH = r'D:/下载/web_driver/msedgedriver.exe'
# 模拟次数
NUM_SIMULATIONS = 10
# 输出文件名
OUTPUT_CSV_FILE = 'vocab_test_results.csv'

# 定义随机点击的概率 (例如, 0.5 代表有50%的几率点击认识)
CLICK_PROBABILITY = 0.5

def run_single_test(driver):
    """运行一次完整的词汇量测试并返回结果"""
    driver.get("https://www.testyourvocab.com/")
    driver.maximize_window() # 将窗口最大化

    recognized_words = []
    unrecognized_words = []

    # --- 第一步：选择单词 ---
    try:
        print("第一步：开始选择单词...")
        word_labels = WebDriverWait(driver, 20).until(
            EC.presence_of_all_elements_located((By.CSS_SELECTOR, "label[for^='word_']"))
        )

        for label in word_labels:
            word = label.text
            # 随机决定是否点击label，这会自动勾选复选框
            if random.random() < CLICK_PROBABILITY:
                driver.execute_script("arguments[0].click();", label)
                recognized_words.append(word)
            else:
                unrecognized_words.append(word)

        # 获取对当前页面html元素的引用，以便稍后检查其是否已过期
        html_element = driver.find_element(By.TAG_NAME, "html")
        # 点击继续按钮
        continue_buttons = WebDriverWait(driver, 20).until(
            EC.presence_of_all_elements_located((By.XPATH, "//button[@data-preply-ds-component='Button' and .//span[text()='Continue']]"))
        )
        continue_button = continue_buttons[-1]
        driver.execute_script("arguments[0].click();", continue_button)
    except TimeoutException:
        print("错误：加载第一页超时或未找到单词元素。")
        return None

    # --- 步骤 1.5：处理中间页面 ---
    try:
        print("步骤 1.5：处理中间页面并继续...")


        # 获取新页面的html引用，以便稍后再次检查
        html_element = driver.find_element(By.TAG_NAME, "html")

        # 点击中间页的继续按钮
        # 网站在第二步前会插入一个问题页面，同样需要点击“继续”
        # 我们找到所有可能的“继续”按钮，并点击最后一个，这通常是正确的操作
        continue_buttons = WebDriverWait(driver, 20).until(
            EC.presence_of_all_elements_located((By.XPATH, "//button[@data-preply-ds-component='Button' and .//span[text()='Continue']]"))
        )
        continue_button = continue_buttons[-1]
        driver.execute_script("arguments[0].click();", continue_button)
    except TimeoutException:
        # 这个页面可能不会出现，所以我们只打印一条信息，而不是终止测试
        print("信息：未找到中间页面或继续按钮，将继续执行下一步。")

    # --- 第二步：选择更多单词 ---
    try:
        print("第二步：开始选择更多单词...")



        # 显式等待第二页的单词元素加载完成
        word_elements = WebDriverWait(driver, 30).until(
            EC.presence_of_all_elements_located((By.CSS_SELECTOR, "label[for^='word_']"))
        )  # div[data-preply-ds-component='Checkbox']

        num_words = len(word_elements)
        for i in range(num_words):
            word = ""
            try:
                # 在每次循环中重新获取所有元素，以避免StaleElementReferenceException
                elements = WebDriverWait(driver, 10).until(
                    EC.presence_of_all_elements_located((By.CSS_SELECTOR, "label[for^='word_']"))
                )
                element = elements[i]

                word = element.text
                # 滚动到元素使其可见
                driver.execute_script("arguments[0].scrollIntoView({block: 'center'});", element)
                time.sleep(0.3)  # 等待滚动和可能的动画效果

                # 随机决定是否点击
                if random.random() < CLICK_PROBABILITY:
                    # 使用WebDriverWait确保元素可点击
                    clickable_element = WebDriverWait(driver, 5).until(
                        EC.element_to_be_clickable(elements[i]) # 使用重新获取的元素
                    )
                    driver.execute_script("arguments[0].click();", clickable_element)
                    recognized_words.append(word)
                else:
                    unrecognized_words.append(word)
            except Exception as e:
                print(f"处理单词 '{word}' 时出错: {e}")
                if word:
                    unrecognized_words.append(word)

        # 再次点击继续按钮以查看结果
        continue_buttons = WebDriverWait(driver, 20).until(
            EC.presence_of_all_elements_located((By.XPATH, "//button[@data-preply-ds-component='Button' and .//span[text()='Continue']]"))
        )
        continue_button = continue_buttons[-1]
        driver.execute_script("arguments[0].click();", continue_button)
    except (TimeoutException, NoSuchElementException):
        print("错误：加载第二页超时或未找到单词元素。")
        return None

    # --- 第三步：获取结果 ---
    try:
        print("第三步：抓取最终结果...")
        result_element = WebDriverWait(driver, 30).until(
            EC.presence_of_element_located((By.CSS_SELECTOR, "div[class*='Gauge_score'] h3[data-preply-ds-component='Heading']"))
        )

        estimated_vocab = result_element.text.replace(',', '')
        print(f"网站预估词汇量: {estimated_vocab}")

        return {
            'recognized_words': recognized_words,
            'unrecognized_words': unrecognized_words,
            'estimated_vocab': int(estimated_vocab)
        }
    except (TimeoutException, NoSuchElementException):
        print("错误：获取最终词汇量结果超时或未找到元素。")
        return None
    except ValueError:
        print(f"错误：无法将预估词汇量 '{estimated_vocab}' 转换为数字。")
        return None

def main():
    """主函数，运行模拟并保存结果"""
    service = Service(executable_path=DRIVER_PATH)
    all_results = []

    for i in range(NUM_SIMULATIONS):
        print(f"\n--- 开始第 {i + 1}/{NUM_SIMULATIONS} 次模拟 ---")
        driver = webdriver.Edge(service=service)
        try:
            result = run_single_test(driver)
            if result:
                all_results.append(result)
                # 打印摘要信息
                print(f"第 {i + 1} 次模拟成功: "
                      f"认识 {len(result['recognized_words'])} 个, "
                      f"不认识 {len(result['unrecognized_words'])} 个, "
                      f"预估词汇量: {result['estimated_vocab']}")
        except Exception as e:
            print(f"在第 {i + 1} 次模拟中发生未知错误: {e}")
        finally:
            driver.quit()

        # 随机暂停，避免请求过于频繁
        time.sleep(random.randint(2, 5))

    # 定义新的输出文件名
    detailed_csv_file = 'word_details.csv'

    # 检查文件是否存在，以决定是否写入表头
    try:
        with open(detailed_csv_file, 'r', newline='', encoding='utf-8') as f:
            has_header = csv.Sniffer().has_header(f.read(1024))
    except FileNotFoundError:
        has_header = False

    print(f"\n所有模拟完成，正在将详细单词列表追加到 {detailed_csv_file}...")
    with open(detailed_csv_file, 'a', newline='', encoding='utf-8') as csvfile:
        writer = csv.writer(csvfile)

        # 如果文件没有表头，则写入表头
        if not has_header:
            writer.writerow(['simulation_run', 'recognized_words', 'unrecognized_words', 'estimated_vocab'])

        # 遍历所有模拟结果并写入
        for i, result_data in enumerate(all_results):
            recognized_list = result_data['recognized_words']
            unrecognized_list = result_data['unrecognized_words']
            estimated_vocab = result_data['estimated_vocab']

            # 写入该次模拟的标识和预估词汇量
            writer.writerow([f'run_{i+1}', '', '', estimated_vocab])

            # 使用itertools.zip_longest写入两列单词
            # 我们在第一列留空，以将单词列表与上面的运行标识对齐
            for row in itertools.zip_longest(recognized_list, unrecognized_list, fillvalue=''):
                writer.writerow(['', row[0], row[1], ''])

    print(f"CSV文件 {detailed_csv_file} 写入成功！")

if __name__ == "__main__":
    main()