.data
num: .word 4096
.bss
a0: .word 0
.text
lui a0,75000
lw a1,num
div,a0,a0,a1
addi a7,zero,1
ecall