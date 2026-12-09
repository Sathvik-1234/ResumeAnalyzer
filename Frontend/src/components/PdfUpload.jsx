// import { useState } from "react";
// import axios from "axios";
//
// function PdfUpload() {
//
//     const [file, setFile] = useState(null);
//     const [result, setResult] = useState(null);
//
//     const uploadPdf = async () => {
//
//         if (!file) {
//             alert("Please select a PDF");
//             return;
//         }
//
//         const formData = new FormData();
//         formData.append("file", file);
//
//         try {
//             const response = await axios.post(
//                 "http://localhost:8080/api/pdf/extract",
//                 formData
//             );
//
//             setResult(response.data);
//
//         } catch (error) {
//             console.error(error);
//             alert("PDF extraction failed");
//         }
//     };
//
//     return (
//         <div>
//             <h2>PDF Text Extractor</h2>
//
//             <input
//                 type="file"
//                 accept=".pdf,application/pdf"
//                 onChange={(e) => setFile(e.target.files[0])}
//             />
//
//             <button onClick={uploadPdf}>
//                 Extract Text
//             </button>
//
//             {result && (
//                 <div>
//                     <h3>{result.fileName}</h3>
//                     <p>Total Pages: {result.totalPages}</p>
//
//                     <textarea
//                         rows="15"
//                         cols="80"
//                         value={result.extractedText}
//                         readOnly
//                     />
//                 </div>
//             )}
//         </div>
//     );
// }
//
// export default PdfUpload;