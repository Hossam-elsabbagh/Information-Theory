DPCM Assignment 05 - Java Implementation

How to compile:
cd src
javac DPCM.java

How to run one experiment:
java DPCM ../input/test_gray.png order1 16 ../output

How to run all required experiments:
java DPCM ../input/test_gray.png all all ../output

Arguments:
1) input image path
2) predictor type: order1, order2, adaptive, or all
3) quantization levels: any integer >= 2, or all for 8, 16, 32
4) output folder

Outputs:
- original_gray.png
- reconstructed_<predictor>_L<levels>.png
- encoded_<predictor>_L<levels>.txt
- results.csv
