package application.mappers

import application.dto.response.ai.ComparisonSideDto
import application.dto.response.ai.TheoryBlockDto
import application.dto.response.ai.TheoryDto
import domain.model.ai.ComparisonSide
import domain.model.ai.ModuleTheory
import domain.model.ai.TheoryBlock

fun TheoryDto.toModuleTheory(): ModuleTheory = ModuleTheory(
    blocks = this.blocks.map { it.toTheoryBlock() },
    keyPoints = this.keyPoints,
)

fun TheoryBlockDto.toTheoryBlock(): TheoryBlock = TheoryBlock(
    type = this.type,
    content = this.content,
    label = this.label,
    items = this.items,
    columns = this.columns,
    rows = this.rows,
    left = this.left?.toComparisonSide(),
    right = this.right?.toComparisonSide()
)

fun ComparisonSideDto.toComparisonSide(): ComparisonSide = ComparisonSide(
    title = this.title,
    items = this.items
)