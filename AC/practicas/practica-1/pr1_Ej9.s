.data
num: .word 75000
.bss
a0: .word 0
.text
lw a0,num
addi a7,zero,1
ecall