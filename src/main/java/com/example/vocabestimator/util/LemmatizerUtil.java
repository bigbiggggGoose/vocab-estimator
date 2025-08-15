package com.example.vocabestimator.util;
import java.util.Map;
import java.util.*;
public class LemmatizerUtil {
    private static final Map<String, String> lemmaDict = Map.ofEntries(
            // go 系列
            Map.entry("went", "go"),
            Map.entry("gone", "go"),
            Map.entry("going", "go"),

            // walk 系列
            Map.entry("walked", "walk"),
            Map.entry("walking", "walk"),

            // study 系列
            Map.entry("studies", "study"),
            Map.entry("studied", "study"),
            Map.entry("studying", "study"),

            // run 系列
            Map.entry("ran", "run"),
            Map.entry("running", "run"),

            // eat 系列
            Map.entry("ate", "eat"),
            Map.entry("eaten", "eat"),
            Map.entry("eating", "eat"),

            // write 系列
            Map.entry("wrote", "write"),
            Map.entry("written", "write"),
            Map.entry("writing", "write"),

            // read 系列（注意：read 的过去式拼写相同但发音不同，这里忽略发音）
            Map.entry("reading", "read"),

            // drive 系列
            Map.entry("drove", "drive"),
            Map.entry("driven", "drive"),
            Map.entry("driving", "drive"),

            // take 系列
            Map.entry("took", "take"),
            Map.entry("taken", "take"),
            Map.entry("taking", "take"),

            // see 系列
            Map.entry("saw", "see"),
            Map.entry("seen", "see"),
            Map.entry("seeing", "see"),

            // buy 系列
            Map.entry("bought", "buy"),
            Map.entry("buying", "buy"),

            // make 系列
            Map.entry("made", "make"),
            Map.entry("making", "make"),

            // have 系列
            Map.entry("had", "have"),
            Map.entry("having", "have"),

            // be 系列
            Map.entry("am", "be"),


            Map.entry("was", "be"),
            Map.entry("were", "be"),
            Map.entry("being", "be"),
            Map.entry("been", "be"),

            // do 系列
            Map.entry("did", "do"),
            Map.entry("done", "do"),
            Map.entry("doing", "do"),

            // speak 系列
            Map.entry("spoke", "speak"),
            Map.entry("spoken", "speak"),
            Map.entry("speaking", "speak"),

            // play 系列
            Map.entry("played", "play"),
            Map.entry("playing", "play"),

            // watch 系列
            Map.entry("watched", "watch"),
            Map.entry("watching", "watch"),

            // open 系列
            Map.entry("opened", "open"),
            Map.entry("opening", "open"),

            // close 系列
            Map.entry("closed", "close"),
            Map.entry("closing", "close"),

            // run 系列复数
            Map.entry("runs", "run"),

            // eat 复数
            Map.entry("eats", "eat"),

            // car 复数
            Map.entry("cars", "car"),

            // dog 复数
            Map.entry("dogs", "dog"),

            // child 复数
            Map.entry("children", "child"),

            // mouse 复数
            Map.entry("mice", "mouse"),

            // person 复数
            Map.entry("people", "person"),

            // other 常见复数


            Map.entry("chairs", "chair"),
            Map.entry("houses", "house"),
            Map.entry("windows", "window"),

            // come 系列
            Map.entry("came", "come"),
            Map.entry("come", "come"),
            Map.entry("coming", "come"),

// give 系列
            Map.entry("gave", "give"),
            Map.entry("given", "give"),
            Map.entry("giving", "give"),

// get 系列
            Map.entry("got", "get"),
            Map.entry("gotten", "get"),
            Map.entry("getting", "get"),

// know 系列
            Map.entry("knew", "know"),
            Map.entry("known", "know"),
            Map.entry("knowing", "know"),

// think 系列
            Map.entry("thought", "think"),
            Map.entry("thinking", "think"),

// bring 系列
            Map.entry("brought", "bring"),
            Map.entry("bringing", "bring"),

// teach 系列
            Map.entry("taught", "teach"),
            Map.entry("teaching", "teach"),

// catch 系列
            Map.entry("caught", "catch"),
            Map.entry("catching", "catch"),

// find 系列
            Map.entry("found", "find"),
            Map.entry("finding", "find"),

// tell 系列
            Map.entry("told", "tell"),
            Map.entry("telling", "tell"),

// leave 系列
            Map.entry("left", "leave"),
            Map.entry("leaving", "leave"),

// keep 系列
            Map.entry("kept", "keep"),
            Map.entry("keeping", "keep"),

// begin 系列
            Map.entry("began", "begin"),
            Map.entry("begun", "begin"),
            Map.entry("beginning", "begin"),

// forget 系列
            Map.entry("forgot", "forget"),
            Map.entry("forgotten", "forget"),
            Map.entry("forgetting", "forget"),

// break 系列
            Map.entry("broke", "break"),
            Map.entry("broken", "break"),
            Map.entry("breaking", "break"),

// choose 系列
            Map.entry("chose", "choose"),
            Map.entry("chosen", "choose"),
            Map.entry("choosing", "choose"),

// fall 系列
            Map.entry("fell", "fall"),
            Map.entry("fallen", "fall"),
            Map.entry("falling", "fall"),

// fly 系列
            Map.entry("flew", "fly"),
            Map.entry("flown", "fly"),
            Map.entry("flying", "fly"),

// grow 系列
            Map.entry("grew", "grow"),
            Map.entry("grown", "grow"),
            Map.entry("growing", "grow"),

// wear 系列
            Map.entry("wore", "wear"),
            Map.entry("worn", "wear"),
            Map.entry("wearing", "wear"),

// swim 系列
            Map.entry("swam", "swim"),
            Map.entry("swum", "swim"),
            Map.entry("swimming", "swim"),

// sing 系列
            Map.entry("sang", "sing"),
            Map.entry("sung", "sing"),
            Map.entry("singing", "sing"),

// drink 系列
            Map.entry("drank", "drink"),
            Map.entry("drunk", "drink"),
            Map.entry("drinking", "drink"),

// ride 系列
            Map.entry("rode", "ride"),
            Map.entry("ridden", "ride"),
            Map.entry("riding", "ride"),

// write 系列（已存在，补充第三人称单数）
            Map.entry("writes", "write"),

// speak 系列（已存在，补充第三人称单数）
            Map.entry("speaks", "speak"),

// do 系列（已存在，补充第三人称单数）
            Map.entry("does", "do"),

// have 系列（已存在，补充第三人称单数）
            Map.entry("has", "have"),

// be 系列（已存在，补充第三人称单数）
            Map.entry("is", "be"),
            Map.entry("are", "be"),

            // 规则复数（-s）
            Map.entry("books", "book"),
            Map.entry("cats", "cat"),
            Map.entry("tables", "table"),
            Map.entry("apples", "apple"),

// 以 -s, -x, -sh, -ch 结尾加 -es
            Map.entry("buses", "bus"),
            Map.entry("boxes", "box"),
            Map.entry("dishes", "dish"),
            Map.entry("watches", "watch"),

// 以辅音 + y 结尾，变 y 为 i + es
            Map.entry("cities", "city"),
            Map.entry("babies", "baby"),
            Map.entry("stories", "story"),

// 不规则复数
            Map.entry("men", "man"),
            Map.entry("women", "woman"),
            Map.entry("feet", "foot"),
            Map.entry("teeth", "tooth"),
            Map.entry("geese", "goose"),
            Map.entry("fish", "fish"),  // 单复数同形
            Map.entry("sheep", "sheep"),  // 单复数同形
            Map.entry("deer", "deer") // 单复数同形
            );


    public static String lemmatize(String word) {
        return lemmaDict.getOrDefault(word, word); // 未匹配则返回原词
    }
}
