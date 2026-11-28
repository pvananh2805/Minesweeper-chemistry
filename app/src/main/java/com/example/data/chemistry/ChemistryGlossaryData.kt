package com.example.data.chemistry

import com.example.domain.model.GlossaryCategory
import com.example.domain.model.GlossaryTerm
import java.text.Normalizer

object ChemistryGlossaryData {

  val terms: List<GlossaryTerm> =
    listOf(
      GlossaryTerm(
        id = "term_hoa_tri",
        term = "Hóa trị (Valence)",
        symbolOrFormula = "a × x = b × y",
        category = GlossaryCategory.FOUNDATION_THCS,
        gradeRange = "Lớp 8",
        definition =
          "Hóa trị là con số biểu thị khả năng liên kết của nguyên tử nguyên tố này với nguyên tử nguyên tố khác, lấy hóa trị của H làm đơn vị (I) và O là hai đơn vị (II).",
        chemicalContext =
          "Trong ngân hàng câu hỏi THCS, quy tắc hóa trị dùng để lập nhanh công thức hóa học hợp chất AₓBᵧ và xác định hóa trị của Fe, Al, C, S, N trong oxit hoặc muối.",
        example = "Trong Al₂O₃: O hóa trị II nên Al có hóa trị III vì 2 × III = 3 × II.",
        relatedTopics = listOf("Hóa trị và công thức hóa học", "Các loại hợp chất vô cơ"),
        keywords = listOf("hoa tri", "quy tac hoa tri", "cong thuc hoa hoc", "h2o", "al2o3", "co2"),
      ),
      GlossaryTerm(
        id = "term_mol",
        term = "Số mol (n) & Khối lượng mol (M)",
        symbolOrFormula = "n = m / M = V / 22,4",
        category = GlossaryCategory.CALCULATION_LAB,
        gradeRange = "Lớp 8–12",
        definition =
          "Mol là lượng chất chứa 6,022 × 10²³ (số Avogadro) nguyên tử hoặc phân tử chất đó. Khối lượng mol (M, g/mol) có trị số bằng nguyên tử khối hoặc phân tử khối.",
        chemicalContext =
          "Là đại lượng trung tâm trong hầu hết bài toán tính toán hóa học: quy đổi giữa khối lượng (m), thể tích khí ở đktc (V) và tỉ lệ hệ số phương trình phản ứng.",
        example = "112 g Fe (M = 56) ứng với n = 112 / 56 = 2 mol; 67,2 lít O₂ (đktc) ứng với 3 mol.",
        relatedTopics = listOf("Mol và tính toán hóa học", "Tính toán số mol, nồng độ"),
        keywords = listOf("so mol", "khoi luong mol", "avogadro", "dktc", "22.4", "the tich khi"),
      ),
      GlossaryTerm(
        id = "term_nong_do_mol",
        term = "Nồng độ mol (CM) & Nồng độ phần trăm (C%)",
        symbolOrFormula = "CM = n / V(lít) | C% = (mct / mdd) × 100%",
        category = GlossaryCategory.CALCULATION_LAB,
        gradeRange = "Lớp 8–12",
        definition =
          "Nồng độ mol biểu thị số mol chất tan có trong 1 lít dung dịch. Nồng độ phần trăm cho biết số gam chất tan có trong 100 gam dung dịch.",
        chemicalContext =
          "Thường xuất hiện trong các câu hỏi pha chế, trung hòa axit–bazơ và tính toán lượng chất tan sau phản ứng trong dung dịch.",
        example = "Hòa tan 40 g NaOH (1 mol) thành 1 lít dung dịch thu được dung dịch NaOH 1M.",
        relatedTopics = listOf("Mol và tính toán hóa học", "Tính toán số mol, nồng độ", "Sự điện li - pH"),
        keywords = listOf("nong do mol", "nong do phan tram", "dung dich", "chat tan", "cm", "c%"),
      ),
      GlossaryTerm(
        id = "term_phuong_trinh_hoa_hoc",
        term = "Phương trình hóa học & Hệ số cân bằng",
        symbolOrFormula = "Σ nguyên tử (trước) = Σ nguyên tử (sau)",
        category = GlossaryCategory.FOUNDATION_THCS,
        gradeRange = "Lớp 8–12",
        definition =
          "Phương trình hóa học biểu diễn ngắn gọn phản ứng hóa học bằng công thức hóa học và hệ số nguyên tối giản sao cho số nguyên tử mỗi nguyên tố ở hai vế bằng nhau.",
        chemicalContext =
          "Cơ sở trực tiếp của dạng bài 'Phương trình hóa học': tìm hệ số x trong cân bằng phản ứng đốt cháy, nhiệt phân, hoặc phản ứng oxi hóa – khử.",
        example = "2KMnO₄ —(t°)→ K₂MnO₄ + MnO₂ + O₂↑ (hệ số O₂ là 1).",
        relatedTopics = listOf("Phản ứng hóa học", "Phản ứng oxi hóa - khử"),
        keywords = listOf("can bang phuong trinh", "he so toi gian", "bao toan nguyen to"),
      ),
      GlossaryTerm(
        id = "term_phan_ung_hoa_hop_phan_huy",
        term = "Phản ứng hóa hợp & Phản ứng phân hủy",
        symbolOrFormula = "A + B → AB | AB → A + B",
        category = GlossaryCategory.FOUNDATION_THCS,
        gradeRange = "Lớp 8–9",
        definition =
          "Phản ứng hóa hợp là phản ứng trong đó chỉ có một chất mới được tạo thành từ hai hay nhiều chất ban đầu. Phản ứng phân hủy sinh ra hai hay nhiều chất mới từ một chất ban đầu.",
        chemicalContext =
          "Xuất hiện thường xuyên trong chuỗi phản ứng điều chế O₂ (nhiệt phân KClO₃, KMnO₄) và đốt cháy đơn chất, oxit bazơ tác dụng với nước.",
        example = "Hóa hợp: CaO + H₂O → Ca(OH)₂. Phân hủy: 2KClO₃ —(t°, MnO₂)→ 2KCl + 3O₂↑.",
        relatedTopics = listOf("Phản ứng hóa học", "Oxi - Không khí", "Chuỗi phản ứng vô cơ"),
        keywords = listOf("hoa hop", "phan huy", "nhiet phan", "kclo3", "kmno4", "cao"),
      ),
      GlossaryTerm(
        id = "term_oxi_ozon",
        term = "Oxi (O₂) & Ozon (O₃)",
        symbolOrFormula = "O₂ (duy trì cháy) | O₃ (tính oxi hóa mạnh)",
        category = GlossaryCategory.INORGANIC,
        gradeRange = "Lớp 8 & Lớp 10",
        definition =
          "Oxi và ozon là hai dạng thù hình của nguyên tố oxi. O₂ chiếm ~21% thể tích không khí và duy trì sự cháy, còn O₃ có 3 nguyên tử O và tính oxi hóa mạnh hơn.",
        chemicalContext =
          "Trong nhận biết khí, chỉ có O₂ làm que đóm còn tàn đỏ bùng cháy. Ở THPT, O₃ oxi hóa được Ag ở nhiệt độ thường và đẩy I₂ khỏi dung dịch KI.",
        example = "2KI + O₃ + H₂O → 2KOH + I₂ + O₂↑ (làm hồ tinh bột hóa xanh).",
        relatedTopics = listOf("Oxi - Không khí", "Oxi - Lưu huỳnh", "Cấu tạo chất", "Nhận biết chất"),
        keywords = listOf("oxi", "ozon", "thu hinh", "que dom tan do", "khong khi"),
      ),
      GlossaryTerm(
        id = "term_hidro_nuoc",
        term = "Hiđro (H₂) & Phản ứng thế với nước",
        symbolOrFormula = "2Na + 2H₂O → 2NaOH + H₂↑",
        category = GlossaryCategory.FOUNDATION_THCS,
        gradeRange = "Lớp 8–12",
        definition =
          "Khí H₂ là chất khí nhẹ nhất, có tính khử ở nhiệt độ cao (khử CuO, Fe₃O₄) và cháy với ngọn lửa xanh nhạt tạo hơi nước.",
        chemicalContext =
          "Dùng để phân biệt kim loại kiềm/kiềm thổ (Na, K, Ca, Ba phản ứng mạnh với nước ở nhiệt độ thường giải phóng H₂) với kim loại yếu như Cu hoặc oxit CaO.",
        example = "Cho Na vào nước sủi bọt khí H₂ không màu và làm phenolphtalein hóa hồng.",
        relatedTopics = listOf("Nước và Hiđro", "Phân tích thí nghiệm", "Kim loại kiềm - Kiềm thổ - Nhôm"),
        keywords = listOf("hidro", "nuoc", "h2", "h2o", "khu oxit", "kim loai tac dung nuoc"),
      ),
      GlossaryTerm(
        id = "term_axit_bazo_muoi",
        term = "Axit, Bazơ, Oxit & Muối",
        symbolOrFormula = "Axit (H⁺) + Bazơ (OH⁻) → Muối + H₂O",
        category = GlossaryCategory.FOUNDATION_THCS,
        gradeRange = "Lớp 8–11",
        definition =
          "Axit làm quỳ tím hóa đỏ và phản ứng với bazơ, oxit bazơ, kim loại hoạt động. Bazơ tan (kiềm) làm quỳ tím hóa xanh và phenolphtalein hóa hồng.",
        chemicalContext =
          "Nền tảng cho các câu hỏi phân loại hợp chất vô cơ, phản ứng trung hòa và nhận biết dung dịch bằng chất chỉ thị màu.",
        example = "HCl (đỏ quỳ), NaOH (xanh quỳ), NaCl (trung tính, không đổi màu quỳ).",
        relatedTopics = listOf("Axit - Bazơ - Muối cơ bản", "Các loại hợp chất vô cơ", "Nhận biết chất"),
        keywords = listOf("axit", "bazo", "kiem", "muoi", "oxit", "trung hoa", "quy tim"),
      ),
      GlossaryTerm(
        id = "term_chat_chi_thi",
        term = "Chất chỉ thị màu (Quỳ tím & Phenolphtalein)",
        symbolOrFormula = "Quỳ: pH<7 Đỏ | pH>7 Xanh • PP: pH>8,3 Hồng",
        category = GlossaryCategory.CALCULATION_LAB,
        gradeRange = "Lớp 8–12",
        definition =
          "Chất chỉ thị axit–bazơ là chất hữu cơ thay đổi màu sắc tùy thuộc vào độ pH của môi trường dung dịch.",
        chemicalContext =
          "Thuốc thử phổ biến nhất trong dạng bài 'Nhận biết chất' để tách nhanh nhóm axit (HCl, H₂SO₄, CH₃COOH), kiềm (NaOH, Ba(OH)₂) và muối trung tính.",
        example = "Dung dịch NaOH và NH₃ đều làm phenolphtalein không màu chuyển sang màu hồng.",
        relatedTopics = listOf("Axit - Bazơ - Muối cơ bản", "Nhận biết chất", "Sự điện li - pH"),
        keywords = listOf("quy tim", "phenolphtalein", "chi thi mau", "nhan biet"),
      ),
      GlossaryTerm(
        id = "term_nguyen_tu",
        term = "Cấu tạo nguyên tử & Số hiệu nguyên tử (Z)",
        symbolOrFormula = "Z = p = e | A = Z + N",
        category = GlossaryCategory.GENERAL_CHEMISTRY,
        gradeRange = "Lớp 10",
        definition =
          "Nguyên tử gồm hạt nhân mang điện dương (chứa proton p và nơtron n) và vỏ mang điện âm (chứa electron e). Nguyên tử trung hòa về điện nên số p = số e = Z.",
        chemicalContext =
          "Dùng để xác định số hạt mang điện (2Z), số khối (A), phân lớp electron ngoài cùng và vị trí nguyên tố trong Bảng tuần hoàn.",
        example = "Nguyên tử Na (Z = 11, A = 23) có 11 proton, 11 electron và 12 nơtron.",
        relatedTopics = listOf("Nguyên tử", "Cấu tạo chất", "Bảng tuần hoàn"),
        keywords = listOf("proton", "notron", "electron", "so khoi", "so hieu nguyen tu", "dong vi"),
      ),
      GlossaryTerm(
        id = "term_cau_hinh_e",
        term = "Cấu hình electron & Lớp vỏ nguyên tử",
        symbolOrFormula = "1s² 2s² 2p⁶ 3s² 3p⁶ ...",
        category = GlossaryCategory.GENERAL_CHEMISTRY,
        gradeRange = "Lớp 10",
        definition =
          "Cấu hình electron mô tả sự phân bố các electron trên các phân lớp s (tối đa 2e), p (6e), d (10e), f (14e) theo thứ tự mức năng lượng tăng dần.",
        chemicalContext =
          "Từ số electron lớp ngoài cùng suy ra tính kim loại (1, 2, 3e), phi kim (5, 6, 7e), khí hiếm (8e, trừ He là 2e) và số thứ tự nhóm A.",
        example = "Cl (Z = 17): 1s² 2s² 2p⁶ 3s² 3p⁵ → có 7 electron lớp ngoài cùng, là phi kim điển hình.",
        relatedTopics = listOf("Nguyên tử", "Bảng tuần hoàn", "Cấu tạo phân tử"),
        keywords = listOf("cau hinh electron", "lop ngoai cung", "obitan", "phan lop", "khi hiem"),
      ),
      GlossaryTerm(
        id = "term_bang_tuan_hoan",
        term = "Bảng tuần hoàn các nguyên tố hóa học",
        symbolOrFormula = "Chu kì = số lớp e | Nhóm A = số e ngoài cùng",
        category = GlossaryCategory.GENERAL_CHEMISTRY,
        gradeRange = "Lớp 9–10",
        definition =
          "Sắp xếp các nguyên tố theo chiều tăng dần điện tích hạt nhân Z, chia thành các chu kì (hàng ngang) và nhóm (cột dọc) thể hiện sự biến đổi tuần hoàn tính chất.",
        chemicalContext =
          "Trong một chu kì từ trái sang phải: bán kính giảm, độ âm điện và tính phi kim tăng, tính kim loại giảm. Trong nhóm A từ trên xuống dưới thì ngược lại.",
        example = "Nhóm IA (kim loại kiềm) đều có 1 electron hóa trị; nhóm VIIA (halogen) có 7e.",
        relatedTopics = listOf("Bảng tuần hoàn", "Kim loại - Phi kim THCS"),
        keywords = listOf("chu ki", "nhom a", "do am dien", "ban kinh nguyen tu", "mendeleev"),
      ),
      GlossaryTerm(
        id = "term_lien_ket_hoa_hoc",
        term = "Liên kết ion & Liên kết cộng hóa trị",
        symbolOrFormula = "Δχ ≥ 1,7 (Ion) | Δχ < 1,7 (Cộng hóa trị)",
        category = GlossaryCategory.GENERAL_CHEMISTRY,
        gradeRange = "Lớp 10",
        definition =
          "Liên kết ion hình thành do lực hút tĩnh điện giữa các ion mang điện trái dấu (nhường–nhận e). Liên kết cộng hóa trị hình thành bằng một hay nhiều cặp electron dùng chung.",
        chemicalContext =
          "Liên kết cộng hóa trị gồm không cực (H₂, Cl₂, N₂), có cực (HCl, H₂O, NH₃) và phân biệt hợp chất ion (NaCl, CaO) có nhiệt độ nóng chảy cao.",
        example = "Trong phân tử N₂ có 1 liên kết ba (1 liên kết σ và 2 liên kết π) nên rất bền ở nhiệt độ thường.",
        relatedTopics = listOf("Liên kết hóa học", "Cấu tạo phân tử"),
        keywords = listOf("lien ket ion", "cong hoa tri", "do am dien", "cap electron dung chung", "sigma", "pi"),
      ),
      GlossaryTerm(
        id = "term_cau_tao_phan_tu",
        term = "Công thức cấu tạo & Số liên kết (σ, π)",
        symbolOrFormula = "Liên kết đơn: 1σ | Đôi: 1σ+1π | Ba: 1σ+2π",
        category = GlossaryCategory.GENERAL_CHEMISTRY,
        gradeRange = "Lớp 8–12",
        definition =
          "Công thức cấu tạo cho biết trật tự và cách thức liên kết giữa các nguyên tử trong phân tử, bao gồm số liên kết đơn, đôi, ba hoặc liên kết cộng hóa trị.",
        chemicalContext =
          "Rất phổ biến trong câu hỏi 'Cấu tạo phân tử': đếm tổng số nguyên tử (NH₃ có 4, CH₄ có 5), đếm số liên kết π hoặc số nhóm chức trong phân tử hữu cơ.",
        example = "CH₂=CH₂ (etilen) có 1 liên kết π; CH≡CH (axetilen) có 2 liên kết π.",
        relatedTopics = listOf("Cấu tạo phân tử", "Cấu tạo chất", "Hiđrocacbon không no"),
        keywords = listOf("cau tao phan tu", "lien ket pi", "lien ket sigma", "cong thuc cau tao"),
      ),
      GlossaryTerm(
        id = "term_oxi_hoa_khu",
        term = "Phản ứng oxi hóa – khử & Số oxi hóa",
        symbolOrFormula = "Khử cho – O nhận | Σ e(nhường) = Σ e(nhận)",
        category = GlossaryCategory.GENERAL_CHEMISTRY,
        gradeRange = "Lớp 10–12",
        definition =
          "Phản ứng oxi hóa – khử là phản ứng hóa học có sự thay đổi số oxi hóa của ít nhất một nguyên tố do sự chuyển dịch electron giữa chất khử và chất oxi hóa.",
        chemicalContext =
          "Chìa khóa cân bằng thăng bằng electron: chất khử nhường e (số oxi hóa tăng), chất oxi hóa nhận e (số oxi hóa giảm). Dùng nhiều với HNO₃, H₂SO₄ đặc, KMnO₄.",
        example = "Fe⁰ → Fe⁺³ + 3e (bị oxi hóa); N⁺⁵ + 3e → N⁺² (NO, bị khử).",
        relatedTopics = listOf("Phản ứng oxi hóa - khử", "Nitơ - Photpho", "Oxi - Lưu huỳnh"),
        keywords = listOf("oxi hoa khu", "so oxi hoa", "chat khu", "chat oxi hoa", "thang bang electron"),
      ),
      GlossaryTerm(
        id = "term_toc_do_phan_ung",
        term = "Tốc độ phản ứng & Chất xúc tác",
        symbolOrFormula = "v = ±ΔC / Δt",
        category = GlossaryCategory.GENERAL_CHEMISTRY,
        gradeRange = "Lớp 10",
        definition =
          "Tốc độ phản ứng đo độ biến thiên nồng độ của chất phản ứng hoặc sản phẩm trong một đơn vị thời gian. Chất xúc tác làm tăng tốc độ phản ứng nhưng không bị tiêu hao sau phản ứng.",
        chemicalContext =
          "Các yếu tố làm tăng tốc độ phản ứng: tăng nồng độ, tăng áp suất (với chất khí), tăng nhiệt độ, tăng diện tích bề mặt tiếp xúc và dùng chất xúc tác phù hợp.",
        example = "MnO₂ là chất xúc tác làm tăng mạnh tốc độ phản ứng nhiệt phân KClO₃ hoặc phân hủy H₂O₂.",
        relatedTopics = listOf("Tốc độ phản ứng", "Phân tích thí nghiệm"),
        keywords = listOf("toc do phan ung", "chat xuc tac", "dien tich tiep xuc", "nhiet do", "ap suat"),
      ),
      GlossaryTerm(
        id = "term_su_dien_li_ph",
        term = "Sự điện li & Thang đo pH",
        symbolOrFormula = "pH = -log[H⁺] | pH + pOH = 14 (25°C)",
        category = GlossaryCategory.GENERAL_CHEMISTRY,
        gradeRange = "Lớp 11",
        definition =
          "Sự điện li là quá trình phân li các chất trong nước thành ion. Thang pH đánh giá độ axit–bazơ: pH < 7 (axit), pH = 7 (trung tính), pH > 7 (bazơ).",
        chemicalContext =
          "Chất điện li mạnh (axit mạnh, bazơ tan, hầu hết muối) phân li hoàn toàn (→), còn axit/bazơ yếu phân li thuận nghịch (⇌). Dùng bảo toàn điện tích trong bài toán dung dịch.",
        example = "Dung dịch HCl 0,01M có [H⁺] = 10⁻² M ⇒ pH = 2. Dung dịch NaOH 0,01M có pH = 12.",
        relatedTopics = listOf("Sự điện li - pH", "Tính toán số mol, nồng độ"),
        keywords = listOf("dien li", "ph", "poh", "bao toan dien tich", "ion", "axit manh"),
      ),
      GlossaryTerm(
        id = "term_trao_doi_ion",
        term = "Phản ứng trao đổi ion trong dung dịch",
        symbolOrFormula = "Tạo ↓ kết tủa, ↑ khí hoặc H₂O (điện li yếu)",
        category = GlossaryCategory.GENERAL_CHEMISTRY,
        gradeRange = "Lớp 9–11",
        definition =
          "Phản ứng trao đổi giữa các chất điện li trong dung dịch chỉ xảy ra khi sản phẩm tạo thành có ít nhất một chất kết tủa, chất bay hơi hoặc chất điện li yếu.",
        chemicalContext =
          "Giúp dự đoán cặp chất nào cùng tồn tại được trong một dung dịch và cặp ion nào phản ứng tạo kết tủa đặc trưng (BaSO₄ trắng, AgCl trắng, Cu(OH)₂ xanh lam).",
        example = "Ba²⁺ + SO₄²⁻ → BaSO₄↓ (trắng, không tan trong axit mạnh).",
        relatedTopics = listOf("Sự điện li - pH", "Nhận biết chất", "Các loại hợp chất vô cơ"),
        keywords = listOf("trao doi ion", "phuong trinh ion rut gon", "ket tua", "baso4", "agcl"),
      ),
      GlossaryTerm(
        id = "term_halogen",
        term = "Nhóm Halogen (F, Cl, Br, I)",
        symbolOrFormula = "Tính oxi hóa: F₂ > Cl₂ > Br₂ > I₂",
        category = GlossaryCategory.INORGANIC,
        gradeRange = "Lớp 10",
        definition =
          "Halogen là các phi kim điển hình nhóm VIIA có 7 electron lớp ngoài cùng. Ở dạng đơn chất tồn tại phân tử X₂ và tính oxi hóa giảm dần từ Flo đến Iot.",
        chemicalContext =
          "Halogen hoạt động hơn đẩy halogen yếu hơn ra khỏi dung dịch muối halogenua. Ion halide Cl⁻, Br⁻, I⁻ nhận biết bằng dung dịch AgNO₃ tạo kết tủa màu khác nhau.",
        example = "AgCl (trắng), AgBr (vàng nhạt), AgI (vàng đậm); AgF tan.",
        relatedTopics = listOf("Halogen", "Nhận biết chất", "Chuỗi phản ứng vô cơ"),
        keywords = listOf("halogen", "clo", "brom", "iot", "flo", "agno3", "nuoc clo"),
      ),
      GlossaryTerm(
        id = "term_h2so4_luu_huynh",
        term = "Lưu huỳnh (S) & Axit Sunfuric (H₂SO₄)",
        symbolOrFormula = "H₂SO₄ loãng (axit) vs H₂SO₄ đặc (oxi hóa mạnh)",
        category = GlossaryCategory.INORGANIC,
        gradeRange = "Lớp 9–10",
        definition =
          "H₂SO₄ loãng có tính axit mạnh thông thường (không tác dụng với Cu, Ag). H₂SO₄ đặc, nóng có tính oxi hóa rất mạnh và tính háo nước.",
        chemicalContext =
          "Điểm hay bẫy trong đề thi: Fe, Al, Cr bị thụ động hóa trong H₂SO₄ đặc, nguội; H₂SO₄ đặc nóng oxi hóa Cu, Fe lên mức +3 và giải phóng khí SO₂ mùi hắc.",
        example = "Cu + 2H₂SO₄ (đặc, t°) → CuSO₄ + SO₂↑ + 2H₂O.",
        relatedTopics = listOf("Oxi - Lưu huỳnh", "Phân tích thí nghiệm", "Phản ứng oxi hóa - khử"),
        keywords = listOf("h2so4", "luu huynh", "so2", "thu dong hoa", "hao nuoc", "axit sunfuric"),
      ),
      GlossaryTerm(
        id = "term_nito_amoniac_hno3",
        term = "Nitơ (N₂), Amoniac (NH₃) & Axit Nitric (HNO₃)",
        symbolOrFormula = "N₂ (N≡N) | NH₃ (bazơ yếu) | HNO₃ (oxi hóa mạnh)",
        category = GlossaryCategory.INORGANIC,
        gradeRange = "Lớp 11",
        definition =
          "N₂ khá trơ ở nhiệt độ thường do liên kết ba bền. NH₃ là khí mùi khai, tan nhiều trong nước tạo dung dịch bazơ yếu. HNO₃ có tính axit và tính oxi hóa rất mạnh.",
        chemicalContext =
          "HNO₃ oxi hóa được hầu hết kim loại (trừ Au, Pt) tạo sản phẩm khử NO, NO₂, N₂O, N₂ hoặc NH₄NO₃ và không giải phóng H₂. Fe, Al, Cr thụ động trong HNO₃ đặc nguội.",
        example = "3Cu + 8HNO₃ (loãng) → 3Cu(NO₃)₂ + 2NO↑ + 4H₂O.",
        relatedTopics = listOf("Nitơ - Photpho", "Phản ứng oxi hóa - khử", "Chuỗi phản ứng vô cơ"),
        keywords = listOf("nito", "amoniac", "nh3", "hno3", "muoi amoni", "san pham khu"),
      ),
      GlossaryTerm(
        id = "term_day_hoat_dong",
        term = "Dãy hoạt động hóa học của kim loại",
        symbolOrFormula = "K Na Ca Mg Al Zn Fe Ni Sn Pb [H] Cu Hg Ag Pt Au",
        category = GlossaryCategory.INORGANIC,
        gradeRange = "Lớp 9–12",
        definition =
          "Sắp xếp các kim loại theo chiều giảm dần mức độ hoạt động hóa học (tính khử giảm dần từ K đến Au).",
        chemicalContext =
          "Quy tắc nhanh: kim loại đứng trước H đẩy được H₂ khỏi dung dịch axit HCl/H₂SO₄ loãng; kim loại đứng trước (trừ K, Na, Ca, Ba) đẩy kim loại đứng sau khỏi dung dịch muối.",
        example = "Fe đẩy Cu ra khỏi CuSO₄ (Fe + CuSO₄ → FeSO₄ + Cu↓), nhưng Cu không phản ứng với HCl.",
        relatedTopics = listOf("Kim loại - Phi kim THCS", "Đại cương kim loại", "Phân tích thí nghiệm"),
        keywords = listOf("day hoat dong", "tinh khu", "day kim loai", "khi h2", "cu", "fe"),
      ),
      GlossaryTerm(
        id = "term_an_mon_dien_hoa",
        term = "Ăn mòn hóa học & Ăn mòn điện hóa",
        symbolOrFormula = "2 điện cực khác bản chất + tiếp xúc + dung dịch điện li",
        category = GlossaryCategory.INORGANIC,
        gradeRange = "Lớp 12",
        definition =
          "Ăn mòn điện hóa học là quá trình oxi hóa – khử trong đó kim loại bị ăn mòn do tác dụng của dung dịch chất điện li và tạo nên dòng electron chuyển dời giữa hai điện cực.",
        chemicalContext =
          "Cực âm (anot) là kim loại mạnh hơn bị oxi hóa (bị ăn mòn). Ví dụ gắn kẽm vào vỏ tàu thép (Fe–Zn trong nước biển): Zn bị ăn mòn thay để bảo vệ Fe.",
        example = "Nhúng thanh Fe vào dung dịch CuSO₄: Cu bám lên Fe tạo pin Fe–Cu gây ăn mòn điện hóa rất nhanh.",
        relatedTopics = listOf("Đại cương kim loại", "Phân tích thí nghiệm"),
        keywords = listOf("an mon dien hoa", "an mon hoa hoc", "anot", "catot", "pin dien hoa", "bao ve"),
      ),
      GlossaryTerm(
        id = "term_kiem_kiem_tho",
        term = "Kim loại kiềm (IA) & Kim loại kiềm thổ (IIA)",
        symbolOrFormula = "IA: Li, Na, K (M⁺) | IIA: Be, Mg, Ca, Ba (M²⁺)",
        category = GlossaryCategory.INORGANIC,
        gradeRange = "Lớp 12",
        definition =
          "Kim loại kiềm thuộc nhóm IA có 1e lớp ngoài cùng, khử rất mạnh, phản ứng mãnh liệt với nước. Kim loại kiềm thổ thuộc nhóm IIA có 2e lớp ngoài cùng.",
        chemicalContext =
          "Thường gặp phản ứng Ca(HCO₃)₂ đun nóng gây cặn (nước cứng tạm thời), NaHCO₃ lưỡng tính và Ca(OH)₂ dùng nhận biết CO₂ làm đục nước vôi trong.",
        example = "Nước cứng tạm thời chứa Ca(HCO₃)₂, Mg(HCO₃)₂ có thể làm mềm bằng đun sôi hoặc dùng Na₂CO₃.",
        relatedTopics = listOf("Kim loại kiềm - Kiềm thổ - Nhôm", "Chuỗi phản ứng vô cơ"),
        keywords = listOf("kim loai kiem", "kiem tho", "nuoc cung", "nahco3", "nuoc voi trong", "na", "ca"),
      ),
      GlossaryTerm(
        id = "term_nhom_luong_tinh",
        term = "Nhôm (Al) & Hợp chất lưỡng tính (Al₂O₃, Al(OH)₃)",
        symbolOrFormula = "Al(OH)₃ tan cả trong HCl và NaOH",
        category = GlossaryCategory.INORGANIC,
        gradeRange = "Lớp 12",
        definition =
          "Chất lưỡng tính là chất vừa tác dụng được với dung dịch axit mạnh, vừa tác dụng được với dung dịch bazơ mạnh (như Al₂O₃, Al(OH)₃, ZnO, Zn(OH)₂, Cr₂O₃).",
        chemicalContext =
          "Lưu ý quan trọng: Kim loại Al tan trong cả HCl và NaOH nhưng Al là kim loại khử mạnh chứ không gọi là chất lưỡng tính; oxit và hiđroxit của Al mới có tính lưỡng tính.",
        example = "Al(OH)₃ + NaOH → NaAlO₂ + 2H₂O (kết tủa keo trắng tan trong kiềm dư).",
        relatedTopics = listOf("Kim loại kiềm - Kiềm thổ - Nhôm", "Phân tích thí nghiệm", "Nhận biết chất"),
        keywords = listOf("luong tinh", "nhom", "al", "al2o3", "al(oh)3", "keo trang", "phan ung nhiet nhom"),
      ),
      GlossaryTerm(
        id = "term_sat_crom",
        term = "Sắt (Fe), Hợp chất Fe(II)/Fe(III) & Crom (Cr)",
        symbolOrFormula = "Fe (0 → +2, +3) | Cr (+2, +3, +6)",
        category = GlossaryCategory.INORGANIC,
        gradeRange = "Lớp 12",
        definition =
          "Sắt có hai mức oxi hóa phổ biến là +2 (tính khử & oxi hóa) và +3 (tính oxi hóa). Crom có tính chất tương đồng với sắt ở số oxi hóa +2, +3 và giống lưu huỳnh ở +6.",
        chemicalContext =
          "Nhận biết nhanh: Fe(OH)₂ trắng xanh hóa nâu đỏ trong không khí tạo Fe(OH)₃; dung dịch K₂Cr₂O₇ (da cam) chuyển sang CrO₄²⁻ (vàng) trong môi trường kiềm.",
        example = "Fe + 2HCl → FeCl₂ + H₂↑; 2Fe + 3Cl₂ —(t°)→ 2FeCl₃.",
        relatedTopics = listOf("Sắt - Crom", "Phản ứng oxi hóa - khử", "Chuỗi phản ứng vô cơ"),
        keywords = listOf("sat", "crom", "fe", "fe2o3", "fe3o4", "cr2o3", "k2cr2o7", "nau do"),
      ),
      GlossaryTerm(
        id = "term_hidrocacbon_no",
        term = "Ankan (Hiđrocacbon no)",
        symbolOrFormula = "CₙH₂ₙ₊₂ (n ≥ 1)",
        category = GlossaryCategory.ORGANIC,
        gradeRange = "Lớp 9 & Lớp 11",
        definition =
          "Ankan là hiđrocacbon no mạch hở chỉ chứa toàn liên kết đơn (C–C và C–H), tiêu biểu là metan (CH₄), etan (C₂H₆), propan (C₃H₈).",
        chemicalContext =
          "Phản ứng đặc trưng của ankan là phản ứng thế halogen (Cl₂, Br₂ khan) dưới ánh sáng khuếch tán; không làm mất màu dung dịch nước brom ở điều kiện thường.",
        example = "CH₄ + Cl₂ —(as)→ CH₃Cl + HCl. Đốt cháy ankan luôn cho n(H₂O) > n(CO₂).",
        relatedTopics = listOf("Hiđrocacbon no", "Hiđrocacbon lớp 9", "Cấu tạo phân tử"),
        keywords = listOf("ankan", "metan", "ch4", "no", "phan ung the", "anh sang"),
      ),
      GlossaryTerm(
        id = "term_anken",
        term = "Anken (Hiđrocacbon không no có 1 nối đôi)",
        symbolOrFormula = "CₙH₂ₙ (n ≥ 2) — có 1 liên kết C=C",
        category = GlossaryCategory.ORGANIC,
        gradeRange = "Lớp 9 & Lớp 11",
        definition =
          "Anken là hiđrocacbon không no mạch hở có chứa một liên kết đôi C=C trong phân tử (gồm 1 liên kết σ và 1 liên kết π), tiêu biểu là etilen (C₂H₄).",
        chemicalContext =
          "Liên kết π kém bền giúp anken dễ tham gia phản ứng cộng (H₂, Br₂, HX, H₂O) và phản ứng trùng hợp tạo polime (PE, PP). Làm mất màu nước brom và KMnO₄.",
        example = "CH₂=CH₂ + Br₂ → CH₂Br–CH₂Br (làm mất màu nâu đỏ của dung dịch brom).",
        relatedTopics = listOf("Hiđrocacbon không no", "Hiđrocacbon lớp 9", "Polime"),
        keywords = listOf("anken", "etilen", "c2h4", "noi doi", "phan ung cong", "mat mau brom"),
      ),
      GlossaryTerm(
        id = "term_ankin",
        term = "Ankin (Hiđrocacbon không no có 1 nối ba)",
        symbolOrFormula = "CₙH₂ₙ₋₂ (n ≥ 2) — có 1 liên kết C≡C",
        category = GlossaryCategory.ORGANIC,
        gradeRange = "Lớp 9 & Lớp 11",
        definition =
          "Ankin là hiđrocacbon không no mạch hở chứa một liên kết ba C≡C (1 liên kết σ và 2 liên kết π), tiêu biểu là axetilen (CH≡CH).",
        chemicalContext =
          "Các ank-1-in (có nhóm –C≡CH đầu mạch như axetilen, propin) có H linh động nên phản ứng với AgNO₃/NH₃ tạo kết tủa vàng nhạt đặc trưng để nhận biết.",
        example = "CH≡CH + 2AgNO₃ + 2NH₃ → AgC≡CAg↓ (vàng) + 2NH₄NO₃.",
        relatedTopics = listOf("Hiđrocacbon không no", "Nhận biết chất", "Chuỗi phản ứng hữu cơ"),
        keywords = listOf("ankin", "axetilen", "c2h2", "noi ba", "agno3/nh3", "ket tua vang"),
      ),
      GlossaryTerm(
        id = "term_benzen_thom",
        term = "Benzen & Hiđrocacbon thơm (Aren)",
        symbolOrFormula = "C₆H₆ (vòng benzen) | CₙH₂ₙ₋₆ (n ≥ 6)",
        category = GlossaryCategory.ORGANIC,
        gradeRange = "Lớp 9 & Lớp 11",
        definition =
          "Hiđrocacbon thơm là hợp chất chứa vòng benzen bền vững. Benzen có công thức C₆H₆, vòng 6 cạnh đều với hệ liên hợp π bền.",
        chemicalContext =
          "Benzen dễ thế (với Br₂ lỏng/Fe, HNO₃/H₂SO₄ đặc), khó cộng (cần Ni, t° hoặc ánh sáng) và không làm mất màu dung dịch Br₂ hay KMnO₄ ở điều kiện thường (khác với stiren).",
        example = "Toluen (C₆H₅CH₃) làm mất màu dung dịch KMnO₄ khi đun nóng tạo kali benzoat.",
        relatedTopics = listOf("Hiđrocacbon thơm", "Hiđrocacbon lớp 9"),
        keywords = listOf("benzen", "c6h6", "toluen", "stiren", "aren", "vong thom"),
      ),
      GlossaryTerm(
        id = "term_ancol_etanol",
        term = "Ancol (Rượu etylic) & Bậc của ancol",
        symbolOrFormula = "R–OH | C₂H₅OH (etanol)",
        category = GlossaryCategory.ORGANIC,
        gradeRange = "Lớp 9 & Lớp 11",
        definition =
          "Ancol là hợp chất hữu cơ có nhóm hiđroxyl (–OH) liên kết trực tiếp với nguyên tử cacbon no. Ancol no đơn chức mạch hở có công thức CₙH₂ₙ₊₁OH.",
        chemicalContext =
          "Nhóm –OH linh động phản ứng với Na giải phóng H₂ (n(H₂) = 1/2 n(–OH)). Ancol bậc I bị oxi hóa bởi CuO (t°) tạo anđehit; ancol đa chức có nhóm –OH kề (glixerol) hòa tan Cu(OH)₂ tạo phức xanh lam.",
        example = "2C₂H₅OH + 2Na → 2C₂H₅ONa + H₂↑; C₂H₅OH + O₂ —(men giấm)→ CH₃COOH + H₂O.",
        relatedTopics = listOf("Ancol - Phenol", "Rượu etylic - Axit axetic", "Chuỗi phản ứng hữu cơ"),
        keywords = listOf("ancol", "ruou etylic", "etanol", "c2h5oh", "glixerol", "cu(oh)2", "bac ancol"),
      ),
      GlossaryTerm(
        id = "term_phenol",
        term = "Phenol (C₆H₅OH)",
        symbolOrFormula = "C₆H₅–OH (nhóm –OH gắn trực tiếp vòng benzen)",
        category = GlossaryCategory.ORGANIC,
        gradeRange = "Lớp 11",
        definition =
          "Phenol là hợp chất hữu cơ có nhóm –OH liên kết trực tiếp với nguyên tử cacbon của vòng benzen, thể hiện tính axit yếu (nhưng yếu hơn H₂CO₃).",
        chemicalContext =
          "Khác với ancol, phenol phản ứng được với dung dịch NaOH tạo natri phenolat tan trong nước và phản ứng thế nhanh với nước brom tạo kết tủa trắng 2,4,6-tribromphenol.",
        example = "C₆H₅OH + 3Br₂ → C₆H₂Br₃OH↓ (trắng) + 3HBr.",
        relatedTopics = listOf("Ancol - Phenol", "Nhận biết chất"),
        keywords = listOf("phenol", "c6h5oh", "2,4,6-tribromphenol", "ket tua trang", "axit yeu"),
      ),
      GlossaryTerm(
        id = "term_andehit",
        term = "Anđehit (Nhóm –CHO) & Phản ứng tráng bạc",
        symbolOrFormula = "R–CHO | R–CHO + 2AgNO₃ + 3NH₃ + H₂O → 2Ag↓",
        category = GlossaryCategory.ORGANIC,
        gradeRange = "Lớp 11–12",
        definition =
          "Anđehit là hợp chất hữu cơ có nhóm –CH=O (fomyl) liên kết với nguyên tử C hoặc H. Anđehit no đơn chức mạch hở có công thức CₙH₂ₙO (n ≥ 1).",
        chemicalContext =
          "Nhóm –CHO có tính khử đặc trưng: tham gia phản ứng tráng bạc với AgNO₃/NH₃ tạo kết tủa Ag sáng (tỉ lệ 1 –CHO → 2Ag, riêng HCHO tạo 4Ag) và khử Cu(OH)₂/NaOH đun nóng tạo kết tủa đỏ gạch Cu₂O.",
        example = "HCHO (anđehit fomic) tráng bạc tạo tối đa 4 mol Ag cho mỗi mol HCHO.",
        relatedTopics = listOf("Anđehit - Axit cacboxylic", "Cacbohiđrat", "Nhận biết chất"),
        keywords = listOf("andehit", "trang bac", "trang guong", "hcho", "ch3cho", "cu2o", "do gach"),
      ),
      GlossaryTerm(
        id = "term_axit_cacboxylic",
        term = "Axit cacboxylic (Nhóm –COOH)",
        symbolOrFormula = "R–COOH | CH₃COOH (axit axetic)",
        category = GlossaryCategory.ORGANIC,
        gradeRange = "Lớp 9 & Lớp 11",
        definition =
          "Axit cacboxylic là hợp chất hữu cơ chứa nhóm cacboxyl (–COOH). Là axit yếu nhưng có đầy đủ tính chất của một axit (đổi màu quỳ đỏ, tác dụng kim loại, bazơ, muối cacbonat).",
        chemicalContext =
          "Độ mạnh axit mạnh hơn phenol và H₂CO₃ (nên đẩy được khí CO₂ khỏi muối Na₂CO₃/CaCO₃). Tham gia phản ứng este hóa thuận nghịch với ancol khi có H₂SO₄ đặc, đun nóng.",
        example = "2CH₃COOH + CaCO₃ → (CH₃COO)₂Ca + CO₂↑ + H₂O.",
        relatedTopics = listOf("Anđehit - Axit cacboxylic", "Rượu etylic - Axit axetic", "Este - Lipit"),
        keywords = listOf("axit cacboxylic", "axit axetic", "ch3cooh", "cooh", "este hoa", "hcooh"),
      ),
      GlossaryTerm(
        id = "term_este_lipit",
        term = "Este & Phản ứng xà phòng hóa",
        symbolOrFormula = "R–COO–R' + NaOH —(t°)→ R–COONa + R'–OH",
        category = GlossaryCategory.ORGANIC,
        gradeRange = "Lớp 12",
        definition =
          "Este tạo thành khi thay nhóm –OH ở nhóm cacboxyl của axit cacboxylic bằng nhóm –OR'. Lipit (chất béo) là trieste của glixerol với các axit béo.",
        chemicalContext =
          "Thủy phân este trong môi trường axit là phản ứng thuận nghịch; còn thủy phân trong kiềm (xà phòng hóa) là phản ứng một chiều hoàn toàn. Este của phenol tốn 2 mol NaOH.",
        example = "CH₃COOC₂H₅ (etyl axetat, mùi thơm) + NaOH —(t°)→ CH₃COONa + C₂H₅OH.",
        relatedTopics = listOf("Este - Lipit", "Chuỗi phản ứng hữu cơ"),
        keywords = listOf("este", "lipit", "chat beo", "xa phong hoa", "trieste", "glixerol", "etyl axetat"),
      ),
      GlossaryTerm(
        id = "term_cacbohidrat",
        term = "Cacbohiđrat (Gluxit: Glucozơ, Saccarozơ, Tinh bột, Xenlulozơ)",
        symbolOrFormula = "C₆H₁₂O₆ | C₁₂H₂₂O₁₁ | (C₆H₁₀O₅)ₙ",
        category = GlossaryCategory.ORGANIC,
        gradeRange = "Lớp 9 & Lớp 12",
        definition =
          "Cacbohiđrat là hợp chất hữu cơ tạp chức thường có công thức chung Cₙ(H₂O)ₘ, chia thành monosaccarit (glucozơ, fructozơ), đisaccarit (saccarozơ) và polisaccarit (tinh bột, xenlulozơ).",
        chemicalContext =
          "Glucozơ và fructozơ đều tráng bạc (2Ag) và hòa tan Cu(OH)₂ tạo dung dịch xanh lam. Saccarozơ không tráng bạc nhưng thủy phân cho glucozơ + fructozơ. Tinh bột gặp I₂ tạo màu xanh tím.",
        example = "Thủy phân hoàn toàn 1 mol saccarozơ thu được 2 mol sản phẩm gồm glucozơ và fructozơ.",
        relatedTopics = listOf("Cacbohiđrat", "Gluxit cơ bản", "Nhận biết chất"),
        keywords = listOf("cacbohidrat", "gluxit", "glucozo", "fructozo", "saccarozo", "tinh bot", "xenlulozo"),
      ),
      GlossaryTerm(
        id = "term_amin_aminoaxit",
        term = "Amin, Amino axit & Peptit",
        symbolOrFormula = "R–NH₂ (bazơ) | H₂N–R–COOH (lưỡng tính)",
        category = GlossaryCategory.ORGANIC,
        gradeRange = "Lớp 12",
        definition =
          "Amin có tính bazơ (amin no mạch hở như CH₃NH₂ mạnh hơn NH₃, làm xanh quỳ tím; anilin C₆H₅NH₂ rất yếu không đổi màu quỳ). Amino axit chứa đồng thời nhóm –NH₂ và –COOH nên có tính lưỡng tính.",
        chemicalContext =
          "Peptit hình thành từ các gốc α-amino axit qua liên kết peptit –CO–NH–. Từ tripeptit trở lên (có ≥ 2 liên kết peptit) có phản ứng màu biure với Cu(OH)₂ cho màu tím đặc trưng.",
        example = "Glyxin (H₂N–CH₂–COOH, M = 75) phản ứng được với cả HCl và NaOH.",
        relatedTopics = listOf("Amin - Amino axit - Peptit", "Nhận biết chất"),
        keywords = listOf("amin", "anilin", "amino axit", "glyxin", "alanin", "peptit", "biure", "protein"),
      ),
      GlossaryTerm(
        id = "term_polime",
        term = "Polime (Phản ứng trùng hợp & Trùng ngưng)",
        symbolOrFormula = "n Monome → (–M–)ₙ (Polime)",
        category = GlossaryCategory.ORGANIC,
        gradeRange = "Lớp 9 & Lớp 12",
        definition =
          "Polime là hợp chất có phân tử khối rất lớn do nhiều đơn vị nhỏ (mắt xích) liên kết với nhau tạo nên qua phản ứng trùng hợp hoặc trùng ngưng.",
        chemicalContext =
          "Trùng hợp xảy ra với monome có liên kết bội (etilen → PE, vinyl clorua → PVC, stiren → PS) hoặc vòng kém bền. Trùng ngưng giải phóng phân tử nhỏ như H₂O (nilon-6,6, tơ lapsan).",
        example = "n CH₂=CHCl —(t°, xt, p)→ (–CH₂–CHCl–)ₙ (nhựa PVC).",
        relatedTopics = listOf("Polime", "Hiđrocacbon không no"),
        keywords = listOf("polime", "trung hop", "trung ngung", "pe", "pvc", "nilon", "cao su", "monome"),
      ),
      GlossaryTerm(
        id = "term_nhan_biet_khi_ion",
        term = "Bảng nhận biết nhanh Khí & Ion vô cơ",
        symbolOrFormula = "CO₂ (Ca(OH)₂) • SO₄²⁻ (Ba²⁺) • Cl⁻ (Ag⁺)",
        category = GlossaryCategory.CALCULATION_LAB,
        gradeRange = "Lớp 8–12",
        definition =
          "Phương pháp phân biệt các chất hóa học dựa trên hiện tượng đặc trưng có thể quan sát được: kết tủa màu, sủi bọt khí có màu/mùi hoặc đổi màu chất chỉ thị.",
        chemicalContext =
          "Tổng hợp các thuốc thử kinh điển thường xuất hiện trong các câu đếm số ống nghiệm nhận biết được ở cả cấp THCS và THPT.",
        example = "CO₂ làm đục nước vôi trong; NH₃ làm xanh quỳ tím ẩm; Cu²⁺ tạo kết tủa xanh Cu(OH)₂ với NaOH.",
        relatedTopics = listOf("Nhận biết chất", "Phân tích thí nghiệm"),
        keywords = listOf("nhan biet", "thuoc thu", "ket tua", "sui bot khi", "hien tuong", "co2", "so4"),
      ),
      GlossaryTerm(
        id = "term_chuoi_phan_ung",
        term = "Chiến lược giải Chuỗi phản ứng & Đếm bước",
        symbolOrFormula = "Chất đầu —(1)→ Trung gian —(2)→ Sản phẩm",
        category = GlossaryCategory.CALCULATION_LAB,
        gradeRange = "Lớp 8–12",
        definition =
          "Chuỗi biến hóa yêu cầu xác định đúng điều kiện phản ứng (t°, xúc tác, dung môi) và số bước tối thiểu chuyển hóa từ chất này sang chất khác.",
        chemicalContext =
          "Trong câu hỏi Minesweeper, dạng bài chuỗi phản ứng thường yêu cầu đếm tổng số phản ứng, số phản ứng oxi hóa–khử hoặc số phản ứng hóa hợp/tráng bạc có trong sơ đồ.",
        example = "Chuỗi Cu → CuO → Cu gồm 2 phản ứng: đốt nóng với O₂ rồi khử bằng H₂ hoặc CO.",
        relatedTopics = listOf("Chuỗi phản ứng THCS", "Chuỗi phản ứng vô cơ", "Chuỗi phản ứng hữu cơ"),
        keywords = listOf("chuoi phan ung", "so do chuyen hoa", "dieu che", "dieu kien phan ung"),
      ),
      GlossaryTerm(
        id = "term_phan_tich_thi_nghiem",
        term = "Phân tích thí nghiệm & Đếm phát biểu đúng",
        symbolOrFormula = "Kiểm tra điều kiện + Hiện tượng + Bản chất",
        category = GlossaryCategory.CALCULATION_LAB,
        gradeRange = "Lớp 8–12",
        definition =
          "Dạng bài tổng hợp mô tả nhiều thí nghiệm độc lập và yêu cầu đếm chính xác số thí nghiệm thu được kết tủa, sinh ra khí hoặc xảy ra phản ứng hóa học.",
        chemicalContext =
          "Cần chú ý các chi tiết dễ nhầm: dùng 'dư' hay 'vừa đủ' (ví dụ NaOH dư hòa tan Al(OH)₃, NH₃ dư hòa tan Cu(OH)₂), nhiệt độ thường hay đun nóng, loãng hay đặc.",
        example = "Cho Ba vào dung dịch CuSO₄: Ba phản ứng với nước trước tạo Ba(OH)₂ và H₂↑, sau đó tạo cả BaSO₄↓ và Cu(OH)₂↓.",
        relatedTopics = listOf("Phân tích thí nghiệm", "Nhận biết chất"),
        keywords = listOf("thi nghiem", "phat bieu dung", "du", "ket tua", "giai phong khi"),
      ),
    )

  fun search(
    query: String,
    category: GlossaryCategory = GlossaryCategory.ALL,
  ): List<GlossaryTerm> {
    val categoryFiltered =
      if (category == GlossaryCategory.ALL) terms
      else terms.filter { it.category == category }

    val normalizedQuery = normalizeForSearch(query)
    if (normalizedQuery.isEmpty()) return categoryFiltered

    val tokens = normalizedQuery.split(" ").filter { it.isNotBlank() }
    return categoryFiltered
      .mapNotNull { item ->
        val score = matchScore(item, normalizedQuery, tokens)
        if (score > 0) item to score else null
      }
      .sortedWith(compareByDescending<Pair<GlossaryTerm, Int>> { it.second }.thenBy { it.first.term })
      .map { it.first }
  }

  private fun matchScore(
    item: GlossaryTerm,
    fullQuery: String,
    tokens: List<String>,
  ): Int {
    val normTerm = normalizeForSearch(item.term)
    val normFormula = normalizeForSearch(item.symbolOrFormula.orEmpty())
    val normTopics = normalizeForSearch(item.relatedTopics.joinToString(" "))
    val normKeywords = normalizeForSearch(item.keywords.joinToString(" "))
    val normBody = normalizeForSearch("${item.definition} ${item.chemicalContext} ${item.example} ${item.gradeRange}")
    val combined = "$normTerm $normFormula $normTopics $normKeywords $normBody"

    if (tokens.any { it !in combined }) return 0

    var score = 1
    if (fullQuery in normTerm) score += 10
    if (fullQuery in normFormula) score += 8
    if (fullQuery in normTopics) score += 6
    if (fullQuery in normKeywords) score += 5
    tokens.forEach { token ->
      if (token in normTerm) score += 4
      if (token in normFormula) score += 3
      if (token in normTopics || token in normKeywords) score += 2
    }
    return score
  }

  fun normalizeForSearch(raw: String): String {
    val replaced =
      raw
        .replace('đ', 'd')
        .replace('Đ', 'D')
        .replace('₀', '0')
        .replace('₁', '1')
        .replace('₂', '2')
        .replace('₃', '3')
        .replace('₄', '4')
        .replace('₅', '5')
        .replace('₆', '6')
        .replace('₇', '7')
        .replace('₈', '8')
        .replace('₉', '9')
        .replace('⁺', '+')
        .replace('⁻', '-')
        .replace('²', '2')
        .replace('³', '3')
    val decomposed = Normalizer.normalize(replaced, Normalizer.Form.NFD)
    val withoutMarks = DIACRITICS_REGEX.replace(decomposed, "")
    return WHITESPACE_REGEX.replace(withoutMarks.lowercase().trim(), " ")
  }

  private val DIACRITICS_REGEX = "\\p{InCombiningDiacriticalMarks}+".toRegex()
  private val WHITESPACE_REGEX = "\\s+".toRegex()
}
