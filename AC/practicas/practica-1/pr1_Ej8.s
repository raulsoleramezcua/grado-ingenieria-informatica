.data
mem: .word 0
.text
lui t0,%hi(mem)
addi t0,t0 %lo(mem)
addi a1,zero,23
addi a2,zero,4
div a0,a1,a2
sw a0,0,t0
rem a0,a1,a2
sw a0,4,t0